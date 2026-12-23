package com.nexcart.service;

import com.nexcart.dto.requestDto.CartItemRequestDto;
import com.nexcart.dto.responseDto.CartResponseDto;

import java.util.Map;

public interface CartService {
    CartResponseDto addToCart(String userEmail, CartItemRequestDto requestDto);
    CartResponseDto updateItemQuantity(String userEmail, Long productId, Integer quantity);
    CartResponseDto removeFromCart(String userEmail, Long productId);
    CartResponseDto getCart(String userEmail);
    void clearCart(String userEmail);
    Map<Long, Integer> getRawCartItems(String userEmail);
}
