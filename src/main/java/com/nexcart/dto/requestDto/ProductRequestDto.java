package com.nexcart.dto.requestDto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductRequestDto {

    @NotBlank(message = "Product name is required")
    private String name;

    @Positive(message = "price must be greater than zero")
    private double price;

    @Min(value =0, message="quantity cant be negative")
    private int quantity;

    private Long categoryId;

}
