package com.example.demo.service.impl;

import com.example.demo.dto.UserDto;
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
    public Optional<User> findById(Long id) {
        return userRepository.findById(id);
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public void deleteById(Long id) {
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
    @Transactional
    public User createUserFromDto(UserDto userDto) {
        // Создаем билдер для пользователя
        User.UserBuilder userBuilder = User.builder()
                .firstName(userDto.getFirstName())
                .lastName(userDto.getLastName())
                .middleName(userDto.getMiddleName())
                .phone(userDto.getPhone())
                .email(userDto.getEmail())
                .birthDate(userDto.getBirthDate());

        // ОБРАБОТКА АДРЕСА: Ищем адрес ТОЛЬКО если передан его ID
        if (userDto.getAddressId() != null) {
            Address address = addressService.findById(userDto.getAddressId())
                    .orElseThrow(() -> new RuntimeException("Адрес с ID " + userDto.getAddressId() + " не найден"));
            userBuilder.address(address);
        } else {
            // Если addressId is null, явно устанавливаем адрес в null
            userBuilder.address(null);
        }

        // Собираем и сохраняем пользователя
        User user = userBuilder.build();
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void safeDeleteUser(Long userId) {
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
    public void safeDeleteUserWithAddress(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Пользователь с ID {} не найден", userId);
                    return new RuntimeException("Пользователь не найден");
                });

        // Если есть адрес - удаляем и его
        if (user.getAddress() != null) {
            Long addressId = user.getAddress().getId();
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