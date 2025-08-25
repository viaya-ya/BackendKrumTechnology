package com.example.demo.service;

import com.example.demo.dto.AddressDto;
import com.example.demo.model.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface AddressService {
    List<Address> findAll();
    Optional<Address> findById(Long id);
    Address save(Address address);
    void deleteById(Long id);
    List<Address> searchAddresses(String region, String city, String street);
    Page<Address> findAll(Pageable pageable);
    void safeDeleteAddress(Long addressId);
    AddressDto convertToDto(Address address);
    List<AddressDto> convertToDtoList(List<Address> addresses);
}