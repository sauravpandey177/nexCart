package com.nexcart.dto.responseDto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressResponseDto {
    private Long id;
    private String street;
    private String city;
    private String state;
    private String pincode;
    private String country;
}
