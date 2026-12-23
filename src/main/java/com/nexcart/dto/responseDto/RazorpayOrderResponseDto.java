package com.nexcart.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class RazorpayOrderResponseDto {
    private String mode;          // "RAZORPAY" (live test keys) or "DEMO" (built-in simulator)
    private String keyId;         // Public Razorpay Key ID (safe for frontend)
    private String razorpayOrderId;
    private long amountPaise;     // Amount in paise (Rs. 1 = 100 paise)
    private BigDecimal amountInr;
    private String currency;      // "INR"
    private String userEmail;
}
