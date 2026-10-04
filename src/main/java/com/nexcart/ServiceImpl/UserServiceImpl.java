package com.nexcart.ServiceImpl;

import com.nexcart.dto.requestDto.RegisterRequestDto;
import com.nexcart.dto.responseDto.UserResponseDto;
import com.nexcart.entity.User;
import com.nexcart.exception.UserNotFoundException;
import com.nexcart.repository.UserRepository;
import com.nexcart.service.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;


    @Override
    public UserResponseDto registerUser(RegisterRequestDto registerRequestDto) {
        User user = modelMapper.map(registerRequestDto, User.class);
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
