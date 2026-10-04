package com.nexcart.service;

import com.nexcart.dto.requestDto.RegisterRequestDto;
import com.nexcart.dto.responseDto.UserResponseDto;
import com.nexcart.entity.User;
import org.springframework.stereotype.Service;

import java.util.List;

public interface  UserService {

    UserResponseDto registerUser(RegisterRequestDto registerRequestDto);
    UserResponseDto getUserById(Long id);
    List<UserResponseDto> getAllUsers();
}
