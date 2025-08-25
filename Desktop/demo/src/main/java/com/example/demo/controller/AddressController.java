package com.example.demo.controller;

import com.example.demo.dto.AddressDto;
import com.example.demo.model.Address;
import com.example.demo.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
public class AddressController {

    private final AddressService addressService;

    @GetMapping
    public ResponseEntity<List<AddressDto>> getAllAddresses(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String street) {

        List<Address> addresses;
        if (region != null || city != null || street != null) {
            addresses = addressService.searchAddresses(region, city, street);
        } else {
            addresses = addressService.findAll();
        }

        List<AddressDto> addressDtos = addressService.convertToDtoList(addresses);
        return ResponseEntity.ok(addressDtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressDto> getAddressById(@PathVariable Long id) {
        Optional<Address> address = addressService.findById(id);
        return address.map(addr -> ResponseEntity.ok(addressService.convertToDto(addr)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createAddress(@Valid @RequestBody AddressDto addressDto, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(result.getAllErrors());
        }

        // Преобразование DTO в Entity
        Address address = Address.builder()
                .region(addressDto.getRegion())
                .city(addressDto.getCity())
                .street(addressDto.getStreet())
                .house(addressDto.getHouse())
                .apartment(addressDto.getApartment())
                .build();

        Address savedAddress = addressService.save(address);
        AddressDto responseDto = addressService.convertToDto(savedAddress);

        return ResponseEntity.ok(responseDto);
    }

    @PutMapping("/{id}")
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateAddress(@PathVariable Long id, @Valid @RequestBody AddressDto addressDto, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(result.getAllErrors());
        }
        if (!addressService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Address address = Address.builder()
                .id(id)
                .region(addressDto.getRegion())
                .city(addressDto.getCity())
                .street(addressDto.getStreet())
                .house(addressDto.getHouse())
                .apartment(addressDto.getApartment())
                .build();

        Address savedAddress = addressService.save(address);
        AddressDto responseDto = addressService.convertToDto(savedAddress);

        return ResponseEntity.ok(responseDto);
    }

    @DeleteMapping("/{id}")
//    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteAddress(@PathVariable Long id) {
        if (!addressService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        try {
            addressService.safeDeleteAddress(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}