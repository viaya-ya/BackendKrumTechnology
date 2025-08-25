package com.example.demo.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

@Data
public class UserDto {
    private Long id;

    @NotBlank(message = "Имя обязательно для заполнения")
    @Length(max = 50, message = "Имя не должно превышать 50 символов")
    private String firstName;

    @Length(max = 50, message = "Фамилия не должна превышать 50 символов")
    private String lastName;

    @Length(max = 50, message = "Отчество не должно превышать 50 символов")
    private String middleName;

    @Pattern(regexp = "\\d+", message = "Телефон должен содержать только цифры")
    @Length(max = 15, message = "Телефон не должен превышать 15 символов")
    private String phone;

    @Email(message = "Некорректный формат email")
    @Length(max = 100, message = "Email не должен превышать 100 символов")
    private String email;

    @Past(message = "Дата рождения должна быть в прошлом")
    private LocalDate birthDate;

//    @NotNull(message = "Адрес обязателен для заполнения")
    private Long addressId;
}