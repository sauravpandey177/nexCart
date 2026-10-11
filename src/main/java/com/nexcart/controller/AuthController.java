package com.nexcart.controller;

import com.nexcart.dto.requestDto.LoginRequestDto;
import com.nexcart.dto.requestDto.RegisterRequestDto;
import com.nexcart.dto.responseDto.UserResponseDto;
import com.nexcart.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<String> login(
            @RequestBody LoginRequestDto loginRequestDto){

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getEmail(),
                        loginRequestDto.getPassword()
                )
        );
        return ResponseEntity.ok("login successful.");


    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(
            @RequestBody RegisterRequestDto registerRequestDto){
        UserResponseDto responseDto = userService.registerUser(registerRequestDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDto);
    }


}
