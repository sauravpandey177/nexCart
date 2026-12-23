package com.nexcart.service;

import com.nexcart.dto.responseDto.AiChatResponseDto;

public interface AiAssistantService {
    AiChatResponseDto askShoppingAssistant(String query);
}
