package com.nexcart.dto.requestDto;

import jakarta.persistence.Column;

public class RegisterRequestDto {

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

}
