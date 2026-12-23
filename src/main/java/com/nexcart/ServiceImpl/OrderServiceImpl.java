package com.nexcart.ServiceImpl;

import com.nexcart.dto.requestDto.OrderRequestDto;
import com.nexcart.dto.responseDto.OrderItemResponseDto;
import com.nexcart.dto.responseDto.OrderResponseDto;
import com.nexcart.entity.*;
import com.nexcart.enums.OrderStatus;
import com.nexcart.enums.PaymentMethod;
import com.nexcart.enums.PaymentStatus;
import com.nexcart.exception.*;
import com.nexcart.repository.*;
import com.nexcart.service.CartService;
import com.nexcart.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final String IDEMPOTENCY_PREFIX = "idempotency:order:";
    private static final String PRODUCT_LOCK_PREFIX = "lock:product:";

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CartService cartService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedissonClient redissonClient;
    private final CacheManager cacheManager;

    @Override
    @Transactional
    public OrderResponseDto checkout(String userEmail, OrderRequestDto requestDto, String idempotencyKey) {

        // 1. Idempotency check using Redis atomic SETNX (prevents duplicate orders on double-clicks)
        String idemKey = IDEMPOTENCY_PREFIX + userEmail + ":" + idempotencyKey;
        Boolean isFirstRequest = redisTemplate.opsForValue()
                .setIfAbsent(idemKey, "PROCESSING", Duration.ofMinutes(5));

        if (!Boolean.TRUE.equals(isFirstRequest)) {
            throw new DuplicateRequestException("Duplicate checkout request detected. Please wait or use a new Idempotency-Key.");
        }

        try {
            User user = userRepository.findByEmail(userEmail)
                    .orElseThrow(() -> new UserNotFoundException("User not found with email: " + userEmail));

            Address address = addressRepository.findById(requestDto.getAddressId())
                    .orElseThrow(() -> new IllegalArgumentException("Address not found with id: " + requestDto.getAddressId()));

            if (!address.getUser().getId().equals(user.getId())) {
                throw new AccessDeniedException("Address does not belong to current user");
            }

            Map<Long, Integer> rawCart = cartService.getRawCartItems(userEmail);
            if (rawCart.isEmpty()) {
                throw new EmptyCartException("Cannot checkout with an empty cart");
            }

            // Sort product IDs so locks are always acquired in consistent order (prevents deadlocks)
            List<Long> sortedProductIds = new ArrayList<>(rawCart.keySet());
            Collections.sort(sortedProductIds);

            List<RLock> acquiredLocks = new ArrayList<>();
            try {
                // 2. Acquire Redisson distributed locks for all products in cart
                for (Long productId : sortedProductIds) {
                    RLock lock = redissonClient.getLock(PRODUCT_LOCK_PREFIX + productId);
                    boolean locked = lock.tryLock(3, 10, TimeUnit.SECONDS);
                    if (!locked) {
                        throw new InsufficientStockException("Product " + productId + " is currently busy. Please retry.");
                    }
                    acquiredLocks.add(lock);
                }

                // 3. Validate stock and calculate total inside distributed lock
                BigDecimal totalAmount = BigDecimal.ZERO;
                List<OrderItem> orderItems = new ArrayList<>();

                for (Long productId : sortedProductIds) {
                    int requestedQty = rawCart.get(productId);
                    Product product = productRepository.findById(productId)
                            .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

                    if (product.getQuantity() < requestedQty) {
                        throw new InsufficientStockException(
                                "Insufficient stock for " + product.getName() + ". Available: " + product.getQuantity()
                        );
                    }

                    // Deduct inventory
                    product.setQuantity(product.getQuantity() - requestedQty);
                    productRepository.save(product);

                    // Evict stale product from Redis cache
                    Cache productsCache = cacheManager.getCache("products");
                    if (productsCache != null) {
                        productsCache.evict(productId);
                    }

                    BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(requestedQty));
                    totalAmount = totalAmount.add(subtotal);

                    OrderItem item = new OrderItem();
                    item.setProduct(product);
                    item.setQuantity(requestedQty);
                    item.setPrice(product.getPrice());
                    item.setSubtotal(subtotal);
                    orderItems.add(item);
                }

                // 4. Create Order
                Order order = new Order();
                order.setUser(user);
                order.setAddress(address);
                order.setTotalAmount(totalAmount);
                order.setStatus(OrderStatus.CONFIRMED);
                Order savedOrder = orderRepository.save(order);

                for (OrderItem item : orderItems) {
                    item.setOrder(savedOrder);
                }
                orderItemRepository.saveAll(orderItems);

                // 5. Create Payment record
                Payment payment = new Payment();
                payment.setOrder(savedOrder);
                payment.setAmount(totalAmount);
                payment.setPaymentMethod(requestDto.getPaymentMethod());
                payment.setStatus(requestDto.getPaymentMethod() == PaymentMethod.COD
                        ? PaymentStatus.PENDING
                        : PaymentStatus.SUCCESS);
                payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
                Payment savedPayment = paymentRepository.save(payment);

                // 6. Clear Redis Cart
                cartService.clearCart(userEmail);

                log.info("Order {} created successfully for user {}", savedOrder.getId(), userEmail);
                return mapToOrderResponse(savedOrder, orderItems, savedPayment);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Checkout interrupted while acquiring lock", e);
            } finally {
                // Always release locks in reverse order
                for (int i = acquiredLocks.size() - 1; i >= 0; i--) {
                    RLock lock = acquiredLocks.get(i);
                    if (lock.isHeldByCurrentThread()) {
                        lock.unlock();
                    }
                }
            }
        } catch (RuntimeException ex) {
            // Release idempotency key on failure so user can fix cart and retry
            redisTemplate.delete(idemKey);
            throw ex;
        }
    }

    @Override
    public List<OrderResponseDto> getMyOrders(String userEmail) {
        return orderRepository.findByUserEmailOrderByCreatedAtDesc(userEmail)
                .stream()
                .map(order -> {
                    List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
                    Payment payment = paymentRepository.findByOrderId(order.getId()).orElse(null);
                    return mapToOrderResponse(order, items, payment);
                })
                .toList();
    }

    @Override
    public List<OrderResponseDto> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(order -> {
                    List<OrderItem> items = orderItemRepository.findByOrderId(order.getId());
                    Payment payment = paymentRepository.findByOrderId(order.getId()).orElse(null);
                    return mapToOrderResponse(order, items, payment);
                })
                .toList();
    }

    @Override
    public OrderResponseDto getOrderById(String userEmail, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

        if (!order.getUser().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("You are not authorized to view this order");
        }

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        return mapToOrderResponse(order, items, payment);
    }

    @Override
    public OrderResponseDto updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

        order.setStatus(status);
        Order updated = orderRepository.save(order);

        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        Payment payment = paymentRepository.findByOrderId(orderId).orElse(null);
        return mapToOrderResponse(updated, items, payment);
    }

    private OrderResponseDto mapToOrderResponse(Order order, List<OrderItem> items, Payment payment) {
        List<OrderItemResponseDto> itemDtos = items.stream()
                .map(item -> new OrderItemResponseDto(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getSubtotal()
                ))
                .toList();

        return new OrderResponseDto(
                order.getId(),
                order.getStatus(),
                payment != null ? payment.getStatus() : null,
                payment != null ? payment.getPaymentMethod() : null,
                payment != null ? payment.getTransactionId() : null,
                order.getTotalAmount(),
                itemDtos,
                order.getCreatedAt()
        );
    }
}
