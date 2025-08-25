package com.example.demo.controller;

import com.example.demo.dto.UserDto;
import com.example.demo.model.Address;
import com.example.demo.model.User;
import com.example.demo.service.AddressService;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AddressService addressService; // ← Добавлен сервис адресов

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers(
            @RequestParam(required = false) String firstName,
            @RequestParam(required = false) String lastName,
            @RequestParam(required = false) String email) {

        if (firstName != null || lastName != null || email != null) {
            return ResponseEntity.ok(userService.searchUsers(firstName, lastName, email));
        }
        return ResponseEntity.ok(userService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userService.findById(id);
        return user.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createUser(@Valid @RequestBody UserDto userDto, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(result.getAllErrors());
        }

        try {
            User savedUser = userService.createUserFromDto(userDto);
            return ResponseEntity.ok(savedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @Valid @RequestBody UserDto userDto, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(result.getAllErrors());
        }

        if (!userService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        try {
            // Находим адрес
            Address address = addressService.findById(userDto.getAddressId())
                    .orElseThrow(() -> new RuntimeException("Адрес с ID " + userDto.getAddressId() + " не найден"));

            // Обновляем пользователя
            User user = User.builder()
                    .id(id)
                    .firstName(userDto.getFirstName())
                    .lastName(userDto.getLastName())
                    .middleName(userDto.getMiddleName())
                    .phone(userDto.getPhone())
                    .email(userDto.getEmail())
                    .birthDate(userDto.getBirthDate())
                    .address(address)
                    .build();

            return ResponseEntity.ok(userService.save(user));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        if (!userService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        try {
            userService.safeDeleteUser(id); // Используем безопасное удаление
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    // Дополнительный endpoint для удаления с адресом
    @DeleteMapping("/{id}/with-address")
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUserWithAddress(@PathVariable Long id) {
        if (!userService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        try {
            userService.safeDeleteUserWithAddress(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}