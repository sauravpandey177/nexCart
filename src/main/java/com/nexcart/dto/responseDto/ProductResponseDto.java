package com.nexcart.dto.responseDto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductResponseDto {

    private Long id;
    private String name;
    private String description;
    private String brand;
    private String imageUrl;
    private double price;
    private int quantity;
    private Long categoryId;
    private String categoryName;
}
