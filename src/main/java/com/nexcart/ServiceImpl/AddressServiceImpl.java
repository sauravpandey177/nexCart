package com.nexcart.ServiceImpl;

import com.nexcart.dto.requestDto.AddressRequestDto;
import com.nexcart.dto.responseDto.AddressResponseDto;
import com.nexcart.entity.Address;
import com.nexcart.entity.Order;
import com.nexcart.entity.User;
import com.nexcart.exception.UserNotFoundException;
import com.nexcart.repository.AddressRepository;
import com.nexcart.repository.OrderRepository;
import com.nexcart.repository.UserRepository;
import com.nexcart.service.AddressService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Override
    public AddressResponseDto addAddress(String userEmail, AddressRequestDto requestDto) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + userEmail));

        Address address = modelMapper.map(requestDto, Address.class);
        address.setUser(user);

        Address saved = addressRepository.save(address);
        return modelMapper.map(saved, AddressResponseDto.class);
    }

    @Override
    public List<AddressResponseDto> getMyAddresses(String userEmail) {
        return addressRepository.findByUserEmail(userEmail)
                .stream()
                .map(address -> modelMapper.map(address, AddressResponseDto.class))
                .toList();
    }

    @Override
    @Transactional
    public void deleteAddress(String userEmail, Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new IllegalArgumentException("Address not found with id: " + addressId));

        if (!address.getUser().getEmail().equals(userEmail)) {
            throw new AccessDeniedException("You are not authorized to delete this address");
        }

        // Preserve past orders by unlinking this address before deleting (prevents MySQL FK error 1451)
        List<Order> linkedOrders = orderRepository.findByAddressId(addressId);
        if (!linkedOrders.isEmpty()) {
            for (Order order : linkedOrders) {
                order.setAddress(null);
            }
            orderRepository.saveAll(linkedOrders);
        }

        addressRepository.delete(address);
    }
}
