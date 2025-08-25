package com.example.demo.controller;


import com.example.demo.dto.address.AddressRequest;
import com.example.demo.dto.address.AddressResponse;
import com.example.demo.model.Address;
import com.example.demo.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<List<AddressResponse>> getAllAddresses(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String street) {

        List<Address> addresses;
        if (region != null || city != null || street != null) {
            addresses = addressService.searchAddresses(region, city, street);
        } else {
            addresses = addressService.findAll();
        }

        List<AddressResponse> responses = addressService.convertToResponseList(addresses);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressResponse> getAddressById(@PathVariable String id) {
        Optional<Address> address = addressService.findById(id);
        return address.map(addr -> ResponseEntity.ok(addressService.convertToResponse(addr)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/without-users")
    public ResponseEntity<List<AddressResponse>> getAddressesWithoutUsers() {
        List<Address> addresses = addressService.findAddressesWithoutUser();
        List<AddressResponse> responses = addressService.convertToResponseList(addresses);
        return ResponseEntity.ok(responses);
    }


    @PostMapping
    public ResponseEntity<?> createAddress(@Valid @RequestBody AddressRequest request, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(result.getAllErrors());
        }

        Address address = addressService.convertRequestToEntity(request);
        Address savedAddress = addressService.save(address);
        AddressResponse response = addressService.convertToResponse(savedAddress);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAddress(@PathVariable String id, @Valid @RequestBody AddressRequest request, BindingResult result) {
        if (result.hasErrors()) {
            return ResponseEntity.badRequest().body(result.getAllErrors());
        }
        if (!addressService.findById(id).isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Address address = addressService.convertRequestToEntity(request, id);
        Address savedAddress = addressService.save(address);
        AddressResponse response = addressService.convertToResponse(savedAddress);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAddress(@PathVariable String id) {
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