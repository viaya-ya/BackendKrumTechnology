package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Область обязательна для заполнения")
    @Column(nullable = false)
    private String region;

    @NotBlank(message = "Город обязателен для заполнения")
    @Column(nullable = false)
    private String city;

    @NotBlank(message = "Улица обязательна для заполнения")
    @Column(nullable = false)
    private String street;

    @NotBlank(message = "Дом обязателен для заполнения")
    @Column(nullable = false)
    private String house;

    private String apartment;

    @OneToOne(mappedBy = "address")
    @JsonIgnore
    private User user;
}