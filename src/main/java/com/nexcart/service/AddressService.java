package com.nexcart.service;

import com.nexcart.dto.requestDto.AddressRequestDto;
import com.nexcart.dto.responseDto.AddressResponseDto;

import java.util.List;

public interface AddressService {
    AddressResponseDto addAddress(String userEmail, AddressRequestDto requestDto);
    List<AddressResponseDto> getMyAddresses(String userEmail);
    void deleteAddress(String userEmail, Long addressId);
}
