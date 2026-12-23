package com.nexcart.controller;

import com.nexcart.dto.requestDto.AiChatRequestDto;
import com.nexcart.dto.responseDto.AiChatResponseDto;
import com.nexcart.service.AiAssistantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final AiAssistantService aiAssistantService;

    @PostMapping("/chat")
    public ResponseEntity<AiChatResponseDto> chat(@Valid @RequestBody AiChatRequestDto requestDto) {
        return ResponseEntity.ok(aiAssistantService.askShoppingAssistant(requestDto.getQuery()));
    }
}
