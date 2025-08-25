package com.example.demo.dto.address;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AddressRequest {
    @NotBlank(message = "Область обязательна для заполнения")
    private String region;

    @NotBlank(message = "Город обязателен для заполнения")
    private String city;

    @NotBlank(message = "Улица обязательна для заполнения")
    private String street;

    @NotBlank(message = "Дом обязателен для заполнения")
    private String house;

    private String apartment;
}
