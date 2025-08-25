package com.example.demo.dto.users;

import com.example.demo.dto.address.AddressResponse;
import lombok.Data;
import java.time.LocalDate;


@Data
public class UserResponse {
    private String id;
    private String firstName;
    private String lastName;
    private String middleName;
    private String phone;
    private String email;
    private LocalDate birthDate;
    private AddressResponse address;
}