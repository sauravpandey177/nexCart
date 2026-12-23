package com.nexcart.service;

import com.nexcart.dto.requestDto.OrderRequestDto;
import com.nexcart.dto.responseDto.OrderResponseDto;
import com.nexcart.enums.OrderStatus;

import java.util.List;

public interface OrderService {
    OrderResponseDto checkout(String userEmail, OrderRequestDto requestDto, String idempotencyKey);
    List<OrderResponseDto> getMyOrders(String userEmail);
    List<OrderResponseDto> getAllOrders();
    OrderResponseDto getOrderById(String userEmail, Long orderId);
    OrderResponseDto updateOrderStatus(Long orderId, OrderStatus status);
}
