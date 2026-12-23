package com.nexcart.ServiceImpl;

import com.nexcart.dto.requestDto.RegisterRequestDto;
import com.nexcart.dto.responseDto.UserResponseDto;
import com.nexcart.entity.User;
import com.nexcart.enums.Role;
import com.nexcart.exception.UserNotFoundException;
import com.nexcart.repository.UserRepository;
import com.nexcart.service.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;


    @Override
    public UserResponseDto registerUser(RegisterRequestDto registerRequestDto) {
        if (userRepository.existsByEmail(registerRequestDto.getEmail())) {
            throw new IllegalArgumentException("Email is already registered: " + registerRequestDto.getEmail());
        }

        User user = modelMapper.map(registerRequestDto, User.class);

        user.setPassword(
                passwordEncoder.encode(registerRequestDto.getPassword())
                );
        user.setRole(Role.USER);



        User savedUser = userRepository.save(user);

        return modelMapper.map(savedUser, UserResponseDto.class);


    }

    @Override
    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(
                () -> new UserNotFoundException("user not found with id: " + id)
        );

        UserResponseDto responseDto = modelMapper.map(user, UserResponseDto.class);
        return responseDto;

    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(user-> modelMapper.map(user, UserResponseDto.class))
                .toList();
    }
}
