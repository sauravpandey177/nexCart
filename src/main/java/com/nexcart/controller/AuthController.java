package com.nexcart.controller;

import com.nexcart.dto.requestDto.LoginRequestDto;
import com.nexcart.dto.requestDto.RegisterRequestDto;
import com.nexcart.dto.responseDto.AuthResponseDto;
import com.nexcart.dto.responseDto.UserResponseDto;
import com.nexcart.security.CustomUserDetailsService;
import com.nexcart.security.JwtUtil;
import com.nexcart.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.concurrent.TimeUnit;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(
            @Valid @RequestBody LoginRequestDto loginRequestDto) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequestDto.getEmail(),
                        loginRequestDto.getPassword()
                )
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequestDto.getEmail());
        String token = jwtUtil.generateToken(userDetails);
        String role = userDetails.getAuthorities().iterator().next().getAuthority();

        return ResponseEntity.ok(new AuthResponseDto(token, userDetails.getUsername(), role));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(
            @Valid @RequestBody RegisterRequestDto registerRequestDto) {
        UserResponseDto responseDto = userService.registerUser(registerRequestDto);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(responseDto);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            long remainingMs = jwtUtil.getRemainingValidityMs(token);
            if (remainingMs > 0) {
                // Blacklist JWT in Redis until its natural expiry
                redisTemplate.opsForValue().set(
                        "blacklist:token:" + token,
                        "LOGGED_OUT",
                        remainingMs,
                        TimeUnit.MILLISECONDS
                );
            }
        }
        return ResponseEntity.ok("Logged out successfully.");
    }
}
