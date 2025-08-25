package com.example.demo.service.impl;

import com.example.demo.dto.address.AddressResponse;
import com.example.demo.dto.users.UserRequest;
import com.example.demo.dto.users.UserResponse;
import com.example.demo.model.Address;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.AddressService;
import com.example.demo.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final AddressService addressService;

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(String id) {
        return userRepository.findById(id);
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public void deleteById(String id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> searchUsers(String firstName, String lastName, String email) {
        if (firstName != null && !firstName.isEmpty()) {
            return userRepository.findByFirstNameContainingIgnoreCase(firstName);
        } else if (lastName != null && !lastName.isEmpty()) {
            return userRepository.findByLastNameContainingIgnoreCase(lastName);
        } else if (email != null && !email.isEmpty()) {
            return userRepository.findByEmailContainingIgnoreCase(email);
        }
        return findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<User> findAll(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    public UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setMiddleName(user.getMiddleName());
        response.setPhone(user.getPhone());
        response.setEmail(user.getEmail());
        response.setBirthDate(user.getBirthDate());

        if (user.getAddress() != null) {
            AddressResponse addressResponse = new AddressResponse();
            addressResponse.setId(user.getAddress().getId());
            addressResponse.setRegion(user.getAddress().getRegion());
            addressResponse.setCity(user.getAddress().getCity());
            addressResponse.setStreet(user.getAddress().getStreet());
            addressResponse.setHouse(user.getAddress().getHouse());
            addressResponse.setApartment(user.getAddress().getApartment());
            response.setAddress(addressResponse);
        }

        return response;
    }

    @Override
    public List<UserResponse> convertToResponseList(List<User> users) {
        return users.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public User convertRequestToEntity(UserRequest request) {
        User.UserBuilder builder = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .middleName(request.getMiddleName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .birthDate(request.getBirthDate());

        if (request.getAddressId() != null) {
            Address address = addressService.findById(request.getAddressId())
                    .orElseThrow(() -> new RuntimeException("Адрес с ID " + request.getAddressId() + " не найден"));
            builder.address(address);
        } else {
            builder.address(null);
        }

        return builder.build();
    }

    @Override
    public User convertRequestToEntity(UserRequest request, String id) {
        User.UserBuilder builder = User.builder()
                .id(id)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .middleName(request.getMiddleName())
                .phone(request.getPhone())
                .email(request.getEmail())
                .birthDate(request.getBirthDate());

        if (request.getAddressId() != null) {
            Address address = addressService.findById(request.getAddressId())
                    .orElseThrow(() -> new RuntimeException("Адрес с ID " + request.getAddressId() + " не найден"));
            builder.address(address);
        } else {
            builder.address(null);
        }

        return builder.build();
    }

    @Override
    @Transactional
    public void safeDeleteUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Пользователь с ID {} не найден", userId);
                    return new RuntimeException("Пользователь не найден");
                });

        // Разрываем связь с адресом
        user.setAddress(null);
        userRepository.save(user);
        log.info("Связь с адресом разорвана для пользователя {}", userId);

        // Удаляем пользователя
        userRepository.deleteById(userId);
        log.info("Пользователь {} безопасно удален", userId);
    }

    @Override
    @Transactional
    public void safeDeleteUserWithAddress(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Пользователь с ID {} не найден", userId);
                    return new RuntimeException("Пользователь не найден");
                });

        // Если есть адрес - удаляем и его
        if (user.getAddress() != null) {
            String addressId = user.getAddress().getId();
            user.setAddress(null);
            userRepository.save(user);

            // Удаляем адрес
            addressService.safeDeleteAddress(addressId);
            log.info("Адрес {} также удален", addressId);
        }

        // Удаляем пользователя
        userRepository.deleteById(userId);
        log.info("Пользователь {} и его адрес безопасно удалены", userId);
    }

}