package com.example.demo.service.impl;
import com.example.demo.dto.address.AddressRequest;
import com.example.demo.dto.address.AddressResponse;
import com.example.demo.dto.users.UserResponse;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.model.Address;
import com.example.demo.repository.AddressRepository;
import com.example.demo.service.AddressService;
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
public class AddressServiceImpl implements AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository; // Добавляем

    @Override
    @Transactional(readOnly = true)
    public List<Address> findAll() {
        return addressRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Address> findById(String id) {
        return addressRepository.findById(id);
    }

    @Override
    public Address save(Address address) {
        return addressRepository.save(address);
    }


    @Override
    public void deleteById(String id) {
        addressRepository.deleteById(id);
    }

    @Override
    public AddressResponse convertToResponse(Address address) {
        AddressResponse response = new AddressResponse();
        response.setId(address.getId());
        response.setRegion(address.getRegion());
        response.setCity(address.getCity());
        response.setStreet(address.getStreet());
        response.setHouse(address.getHouse());
        response.setApartment(address.getApartment());

        if (address.getUser() != null) {
            UserResponse userResponse = new UserResponse();
            userResponse.setId(address.getUser().getId());
            userResponse.setFirstName(address.getUser().getFirstName());
            userResponse.setLastName(address.getUser().getLastName());
            userResponse.setMiddleName(address.getUser().getMiddleName());
            userResponse.setPhone(address.getUser().getPhone());
            userResponse.setEmail(address.getUser().getEmail());
            userResponse.setBirthDate(address.getUser().getBirthDate());
            // address в UserResponse не устанавливаем, чтобы избежать циклической зависимости
            response.setUser(userResponse);
        }

        return response;
    }

    @Override
    public List<AddressResponse> convertToResponseList(List<Address> addresses) {
        return addresses.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Address convertRequestToEntity(AddressRequest request) {
        return Address.builder()
                .region(request.getRegion())
                .city(request.getCity())
                .street(request.getStreet())
                .house(request.getHouse())
                .apartment(request.getApartment())
                .build();
    }

    @Override
    public Address convertRequestToEntity(AddressRequest request, String id) {
        return Address.builder()
                .id(id)
                .region(request.getRegion())
                .city(request.getCity())
                .street(request.getStreet())
                .house(request.getHouse())
                .apartment(request.getApartment())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Address> searchAddresses(String region, String city, String street) {
        if (region != null && !region.isEmpty()) {
            return addressRepository.findByRegionContainingIgnoreCase(region);
        } else if (city != null && !city.isEmpty()) {
            return addressRepository.findByCityContainingIgnoreCase(city);
        } else if (street != null && !street.isEmpty()) {
            return addressRepository.findByStreetContainingIgnoreCase(street);
        }
        return findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Address> findAll(Pageable pageable) {
        return addressRepository.findAll(pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Address> findAddressesWithoutUser() {
        return addressRepository.findAddressesWithoutUser();
    }

    @Override
    @Transactional
    public void safeDeleteAddress(String addressId) {
        try {
            log.info("Начинаем безопасное удаление адреса: {}", addressId);

            // Проверяем существование адреса
            Address address = addressRepository.findById(addressId)
                    .orElseThrow(() -> {
                        log.warn("Адрес {} не найден", addressId);
                        return new IllegalArgumentException("Адрес не найден: " + addressId);
                    });

            // Находим пользователей с этим адресом
            List<User> users = userRepository.findByAddressId(addressId);
            log.info("Найдено {} пользователей с адресом {}", users.size(), addressId);

            // Разрываем связи
            if (!users.isEmpty()) {
                users.forEach(user -> user.setAddress(null));
                userRepository.saveAll(users); // Явное сохранение
                log.info("Связи с адресом {} разорваны", addressId);
            }

            // Удаляем адрес
            addressRepository.delete(address); // Удаляем сам объект
            log.info("Адрес {} успешно удален", addressId);

        } catch (IllegalArgumentException e) {
            throw e; // Перебрасываем известные исключения
        } catch (Exception e) {
            log.error("Ошибка при удалении адреса {}: {}", addressId, e.getMessage(), e);
            throw new RuntimeException("Не удалось удалить адрес: " + e.getMessage(), e);
        }
    }
}