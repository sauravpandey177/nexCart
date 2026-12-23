package com.nexcart.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AiChatRequestDto {

    @NotBlank(message = "Query cannot be empty")
    private String query;
}
