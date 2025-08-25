package com.example.demo.model;

import jakarta.persistence.*;
import java.util.UUID;

import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.validator.constraints.Length;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class User {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, length = 36)
    private String id; // Используем String вместо UUID

    @NotBlank(message = "Имя обязательно для заполнения")
    @Length(max = 50, message = "Имя не должно превышать 50 символов")
    @Column(nullable = false, length = 50)
    private String firstName;

    @Length(max = 50, message = "Фамилия не должна превышать 50 символов")
    @Column(length = 50)
    private String lastName;

    @Length(max = 50, message = "Отчество не должно превышать 50 символов")
    @Column(length = 50)
    private String middleName;

    @Pattern(regexp = "\\d+", message = "Телефон должен содержать только цифры")
    @Length(max = 15, message = "Телефон не должен превышать 15 символов")
    @Column(length = 15)
    private String phone;

    @Email(message = "Некорректный формат email")
    @Length(max = 100, message = "Email не должен превышать 100 символов")
    @Column(length = 100)
    private String email;

    @Past(message = "Дата рождения должна быть в прошлом")
    @Column(name = "birth_date")
    private LocalDate birthDate;

    @OneToOne(
            cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REFRESH},
            fetch = FetchType.LAZY
    )
    @JoinColumn(name = "address_id", referencedColumnName = "id")
    private Address address;
}