package com.example.demo.config;

import com.example.demo.model.Address;
import com.example.demo.model.User;
import com.example.demo.repository.AddressRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;

    @Override
    public void run(String... args) throws Exception {
        // Проверяем, есть ли уже данные
        if (userRepository.count() == 0 && addressRepository.count() == 0) {
            addTestData();
        }
    }

    private void addTestData() {
        // Создаем адреса вместе с пользователями через каскад
        User user1 = User.builder()
                .firstName("Валера")
                .lastName("Лысенко")
                .middleName("Игоревич")
                .phone("79161234567")
                .email("lysenko@mail.ru")
                .birthDate(LocalDate.of(1985, 3, 15))
                .address(Address.builder()
                        .region("Московская область")
                        .city("Москва")
                        .street("Тверская")
                        .house("15")
                        .apartment("42")
                        .build())
                .build();

        User user2 = User.builder()
                .firstName("Илья")
                .lastName("Белочка")
                .middleName("Юрьевич")
                .phone("79169876543")
                .email("belochka@gmail.com")
                .birthDate(LocalDate.of(1990, 8, 22))
                .address(Address.builder()
                        .region("Ленинградская область")
                        .city("Санкт-Петербург")
                        .street("Невский проспект")
                        .house("25")
                        .apartment("17")
                        .build())
                .build();

        // Сохранение пользователей (адреса сохранятся каскадно)
        userRepository.save(user1);
        userRepository.save(user2);

        System.out.println("Тестовые данные успешно добавлены!");
        System.out.println("Создано пользователей: " + userRepository.count());
        System.out.println("Создано адресов: " + addressRepository.count());
    }
}