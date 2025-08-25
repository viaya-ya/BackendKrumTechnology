package com.example.demo.service.impl;
import com.example.demo.dto.AddressDto;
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
    public Optional<Address> findById(Long id) {
        return addressRepository.findById(id);
    }

    @Override
    public Address save(Address address) {
        return addressRepository.save(address);
    }


    @Override
    public void deleteById(Long id) {
        addressRepository.deleteById(id);
    }

    @Override
    public AddressDto convertToDto(Address address) {
        AddressDto dto = new AddressDto();
        dto.setId(address.getId());
        dto.setRegion(address.getRegion());
        dto.setCity(address.getCity());
        dto.setStreet(address.getStreet());
        dto.setHouse(address.getHouse());
        dto.setApartment(address.getApartment());
        dto.setUserId(address.getUser() != null ? address.getUser().getId() : null);
        return dto;
    }

    @Override
    public List<AddressDto> convertToDtoList(List<Address> addresses) {
        return addresses.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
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
    @Transactional
    public void safeDeleteAddress(Long addressId) {
        try {
            log.info("Начинаем безопасное удаление адреса: {}", addressId);

            // Проверяем существование адреса
            Optional<Address> addressOptional = addressRepository.findById(addressId);
            if (addressOptional.isEmpty()) {
                log.warn("Адрес {} не найден", addressId);
                throw new IllegalArgumentException("Адрес не найден: " + addressId);
            }

            // Находим пользователей с этим адресом
            List<User> users = userRepository.findByAddressId(addressId);
            log.info("Найдено {} пользователей с адресом {}", users.size(), addressId);

            // Разрываем связи
            if (!users.isEmpty()) {
                userRepository.disconnectUsersFromAddress(addressId);
                log.info("Связи с адресом {} разорваны", addressId);
            }

            // Удаляем адрес
            addressRepository.deleteById(addressId);
            log.info("Адрес {} успешно удален", addressId);

        } catch (Exception e) {
            log.error("Ошибка при удалении адреса {}: {}", addressId, e.getMessage(), e);
            throw new RuntimeException("Не удалось удалить адрес: " + e.getMessage(), e);
        }
    }
}