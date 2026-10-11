package com.nexcart.dto.responseDto;

import com.nexcart.enums.Role;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Setter

public class UserResponseDto {

    private Long id;
    private String name;
    private String email;
    private Role role;

    @CreationTimestamp
    private LocalDateTime createdAt;

    // do not write password field here.
}
