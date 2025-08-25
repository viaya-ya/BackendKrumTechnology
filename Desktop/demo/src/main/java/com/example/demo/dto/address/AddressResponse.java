package com.example.demo.dto.address;


import com.example.demo.dto.users.UserResponse;
import lombok.Data;


@Data
public class AddressResponse {
    private String id;
    private String region;
    private String city;
    private String street;
    private String house;
    private String apartment;
    private UserResponse user;
}