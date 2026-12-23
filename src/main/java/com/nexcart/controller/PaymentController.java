package com.nexcart.controller;

import com.nexcart.dto.requestDto.OrderRequestDto;
import com.nexcart.dto.requestDto.RazorpayVerifyRequestDto;
import com.nexcart.dto.responseDto.CartResponseDto;
import com.nexcart.dto.responseDto.OrderResponseDto;
import com.nexcart.dto.responseDto.RazorpayOrderResponseDto;
import com.nexcart.entity.Payment;
import com.nexcart.exception.EmptyCartException;
import com.nexcart.repository.PaymentRepository;
import com.nexcart.service.CartService;
import com.nexcart.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RestController
@RequestMapping("/api/payments/razorpay")
@RequiredArgsConstructor
public class PaymentController {

    private final CartService cartService;
    private final OrderService orderService;
    private final PaymentRepository paymentRepository;

    @Value("${razorpay.key.id:}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret:}")
    private String razorpayKeySecret;

    private boolean isLiveKeyConfigured() {
        return razorpayKeyId != null && !razorpayKeyId.isBlank()
                && razorpayKeySecret != null && !razorpayKeySecret.isBlank();
    }

    @PostMapping("/create-order")
    public ResponseEntity<RazorpayOrderResponseDto> createRazorpayOrder(Authentication authentication) {
        String userEmail = authentication.getName();
        CartResponseDto cart = cartService.getCart(userEmail);

        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new EmptyCartException("Cannot start payment with an empty cart");
        }

        BigDecimal totalInr = cart.getTotalAmount();
        long amountPaise = totalInr.multiply(BigDecimal.valueOf(100)).longValueExact();

        // If real Razorpay Test Keys are configured, call Razorpay Orders API
        if (isLiveKeyConfigured()) {
            String receipt = "nexcart_" + System.currentTimeMillis();
            String orderId = callRazorpayCreateOrderApi(amountPaise, receipt);
            return ResponseEntity.ok(new RazorpayOrderResponseDto(
                    "RAZORPAY", razorpayKeyId, orderId, amountPaise, totalInr, "INR", userEmail
            ));
        }

        // Otherwise return a free built-in Razorpay Test Simulator order (no API keys required!)
        String demoOrderId = "order_test_" + UUID.randomUUID().toString().replace("-", "").substring(0, 14);
        log.info("Created Razorpay DEMO test order {} for {} (Rs. {})", demoOrderId, userEmail, totalInr);
        return ResponseEntity.ok(new RazorpayOrderResponseDto(
                "DEMO", "rzp_test_demo", demoOrderId, amountPaise, totalInr, "INR", userEmail
        ));
    }

    @PostMapping("/verify")
    public ResponseEntity<OrderResponseDto> verifyPaymentAndPlaceOrder(
            Authentication authentication,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody RazorpayVerifyRequestDto verifyDto) {

        String userEmail = authentication.getName();

        // Verify Razorpay HMAC-SHA256 signature when live Test Keys are active
        if (isLiveKeyConfigured()) {
            String payload = verifyDto.getRazorpayOrderId() + "|" + verifyDto.getRazorpayPaymentId();
            String expected = hmacSha256Hex(payload, razorpayKeySecret);
            if (verifyDto.getRazorpaySignature() == null || !expected.equalsIgnoreCase(verifyDto.getRazorpaySignature())) {
                throw new IllegalArgumentException("Invalid Razorpay payment signature");
            }
        } else {
            if (!verifyDto.getRazorpayOrderId().startsWith("order_test_")
                    || !verifyDto.getRazorpayPaymentId().startsWith("pay_test_")) {
                throw new IllegalArgumentException("Invalid demo payment reference");
            }
        }

        OrderRequestDto orderRequest = new OrderRequestDto();
        orderRequest.setAddressId(verifyDto.getAddressId());
        orderRequest.setPaymentMethod(verifyDto.getPaymentMethod());

        String key = (idempotencyKey != null && !idempotencyKey.isBlank())
                ? idempotencyKey
                : verifyDto.getRazorpayPaymentId();

        OrderResponseDto order = orderService.checkout(userEmail, orderRequest, key);

        // Save the real/demo Razorpay Payment ID as the order's transactionId
        Payment payment = paymentRepository.findByOrderId(order.getOrderId()).orElse(null);
        if (payment != null) {
            payment.setTransactionId(verifyDto.getRazorpayPaymentId());
            paymentRepository.save(payment);
            order.setTransactionId(verifyDto.getRazorpayPaymentId());
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    private String callRazorpayCreateOrderApi(long amountPaise, String receipt) {
        try {
            String body = String.format(
                    "{\"amount\":%d,\"currency\":\"INR\",\"receipt\":\"%s\"}",
                    amountPaise, receipt
            );
            String credentials = Base64.getEncoder().encodeToString(
                    (razorpayKeyId + ":" + razorpayKeySecret).getBytes(StandardCharsets.UTF_8)
            );
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://api.razorpay.com/v1/orders"))
                    .header("Authorization", "Basic " + credentials)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = HttpClient.newHttpClient()
                    .send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.error("Razorpay order API failed ({}): {}", response.statusCode(), response.body());
                throw new IllegalArgumentException("Razorpay order creation failed. Check your Test Key ID & Secret.");
            }

            Matcher matcher = Pattern.compile("\"id\"\\s*:\\s*\"(order_[^\"]+)\"").matcher(response.body());
            if (matcher.find()) {
                return matcher.group(1);
            }
            throw new IllegalArgumentException("Could not read order ID from Razorpay response.");
        } catch (IllegalArgumentException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Error calling Razorpay API", ex);
            throw new IllegalArgumentException("Failed to contact Razorpay: " + ex.getMessage());
        }
    }

    private String hmacSha256Hex(String data, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] raw = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(raw.length * 2);
            for (byte b : raw) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception ex) {
            throw new RuntimeException("Failed to verify Razorpay signature", ex);
        }
    }
}
