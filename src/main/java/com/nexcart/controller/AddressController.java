package com.nexcart.controller;

import com.nexcart.dto.requestDto.AddressRequestDto;
import com.nexcart.dto.responseDto.AddressResponseDto;
import com.nexcart.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @PostMapping
    public ResponseEntity<AddressResponseDto> addAddress(
            Authentication authentication,
            @Valid @RequestBody AddressRequestDto requestDto) {

        AddressResponseDto response = addressService.addAddress(authentication.getName(), requestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<AddressResponseDto>> getMyAddresses(Authentication authentication) {
        return ResponseEntity.ok(addressService.getMyAddresses(authentication.getName()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(
            Authentication authentication,
            @PathVariable Long id) {

        addressService.deleteAddress(authentication.getName(), id);
        return ResponseEntity.noContent().build();
    }
}
