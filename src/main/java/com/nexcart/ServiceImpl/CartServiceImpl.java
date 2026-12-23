package com.nexcart.ServiceImpl;

import com.nexcart.dto.requestDto.CartItemRequestDto;
import com.nexcart.dto.responseDto.CartItemResponseDto;
import com.nexcart.dto.responseDto.CartResponseDto;
import com.nexcart.entity.Product;
import com.nexcart.exception.InsufficientStockException;
import com.nexcart.exception.ProductNotFoundException;
import com.nexcart.repository.ProductRepository;
import com.nexcart.service.CartService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final String CART_KEY_PREFIX = "cart:user:";
    private static final Duration CART_TTL = Duration.ofDays(7);

    private final RedisTemplate<String, Object> redisTemplate;
    private final ProductRepository productRepository;

    private String getCartKey(String userEmail) {
        return CART_KEY_PREFIX + userEmail;
    }

    @Override
    public CartResponseDto addToCart(String userEmail, CartItemRequestDto requestDto) {
        Product product = productRepository.findById(requestDto.getProductId())
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + requestDto.getProductId()));

        String cartKey = getCartKey(userEmail);
        String field = String.valueOf(requestDto.getProductId());

        HashOperations<String, String, Object> hashOps = redisTemplate.opsForHash();
        Object existingObj = hashOps.get(cartKey, field);
        int currentQty = existingObj != null ? ((Number) existingObj).intValue() : 0;
        int newQty = currentQty + requestDto.getQuantity();

        if (newQty > product.getQuantity()) {
            throw new InsufficientStockException("Only " + product.getQuantity() + " units available for " + product.getName());
        }

        hashOps.put(cartKey, field, newQty);
        redisTemplate.expire(cartKey, CART_TTL);

        log.info("Updated Redis cart for user {} - product {} qty {}", userEmail, product.getId(), newQty);
        return getCart(userEmail);
    }

    @Override
    public CartResponseDto updateItemQuantity(String userEmail, Long productId, Integer quantity) {
        if (quantity <= 0) {
            return removeFromCart(userEmail, productId);
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

        if (quantity > product.getQuantity()) {
            throw new InsufficientStockException("Only " + product.getQuantity() + " units available for " + product.getName());
        }

        String cartKey = getCartKey(userEmail);
        redisTemplate.opsForHash().put(cartKey, String.valueOf(productId), quantity);
        redisTemplate.expire(cartKey, CART_TTL);

        return getCart(userEmail);
    }

    @Override
    public CartResponseDto removeFromCart(String userEmail, Long productId) {
        String cartKey = getCartKey(userEmail);
        redisTemplate.opsForHash().delete(cartKey, String.valueOf(productId));
        return getCart(userEmail);
    }

    @Override
    public CartResponseDto getCart(String userEmail) {
        Map<Long, Integer> rawItems = getRawCartItems(userEmail);

        List<CartItemResponseDto> items = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        int totalItems = 0;

        for (Map.Entry<Long, Integer> entry : rawItems.entrySet()) {
            Long productId = entry.getKey();
            Integer qty = entry.getValue();

            Product product = productRepository.findById(productId).orElse(null);
            if (product == null) {
                continue;
            }

            BigDecimal subtotal = product.getPrice().multiply(BigDecimal.valueOf(qty));
            items.add(new CartItemResponseDto(
                    product.getId(),
                    product.getName(),
                    product.getPrice(),
                    qty,
                    subtotal
            ));
            totalAmount = totalAmount.add(subtotal);
            totalItems += qty;
        }

        return new CartResponseDto(items, totalAmount, totalItems);
    }

    @Override
    public void clearCart(String userEmail) {
        redisTemplate.delete(getCartKey(userEmail));
    }

    @Override
    public Map<Long, Integer> getRawCartItems(String userEmail) {
        String cartKey = getCartKey(userEmail);
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(cartKey);

        Map<Long, Integer> result = new HashMap<>();
        for (Map.Entry<Object, Object> entry : entries.entrySet()) {
            Long productId = Long.valueOf(entry.getKey().toString());
            Integer qty = ((Number) entry.getValue()).intValue();
            result.put(productId, qty);
        }
        return result;
    }
}
