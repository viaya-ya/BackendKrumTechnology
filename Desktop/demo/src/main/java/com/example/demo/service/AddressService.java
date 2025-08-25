package com.example.demo.service;

import com.example.demo.dto.address.AddressRequest;
import com.example.demo.dto.address.AddressResponse;
import com.example.demo.model.Address;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;



public interface AddressService {
    List<Address> findAll();
    Optional<Address> findById(String id);
    Address save(Address address);
    void deleteById(String id);
    List<Address> searchAddresses(String region, String city, String street);
    Page<Address> findAll(Pageable pageable);
    void safeDeleteAddress(String addressId);

    List<Address> findAddressesWithoutUser();

    AddressResponse convertToResponse(Address address);
    List<AddressResponse> convertToResponseList(List<Address> addresses);
    Address convertRequestToEntity(AddressRequest request);
    Address convertRequestToEntity(AddressRequest request, String id);
}