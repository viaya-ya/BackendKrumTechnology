package com.example.demo.service;

import com.example.demo.dto.users.UserRequest;
import com.example.demo.dto.users.UserResponse;
import com.example.demo.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


import java.util.List;
import java.util.Optional;



public interface UserService {
    List<User> findAll();
    Optional<User> findById(String id);
    User save(User user);
    void deleteById(String id);
    List<User> searchUsers(String firstName, String lastName, String email);
    Page<User> findAll(Pageable pageable);


    UserResponse convertToResponse(User user);
    List<UserResponse> convertToResponseList(List<User> users);
    User convertRequestToEntity(UserRequest request);
    User convertRequestToEntity(UserRequest request, String id);
    void safeDeleteUser(String userId);
    void safeDeleteUserWithAddress(String userId);
}