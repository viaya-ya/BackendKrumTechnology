package com.example.demo.model;

import jakarta.persistence.*;
import java.util.UUID;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.hibernate.annotations.GenericGenerator;

@Entity
@Table(name = "addresses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Address {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, length = 36)
    private String id;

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

    @OneToOne(mappedBy = "address", fetch = FetchType.LAZY)
    @JsonIgnore
    private User user;
}