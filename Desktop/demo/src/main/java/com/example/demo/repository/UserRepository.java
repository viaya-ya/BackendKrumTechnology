package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    // Находим пользователей по ID адреса
    List<User> findByAddressId(Long addressId);

    // Метод для разрыва связи с адресом
    @Transactional
    @Modifying
    @Query("UPDATE User u SET u.address = null WHERE u.address.id = :addressId")
    void disconnectUsersFromAddress(@Param("addressId") Long addressId);

    List<User> findByFirstNameContainingIgnoreCase(String firstName);
    List<User> findByLastNameContainingIgnoreCase(String lastName);
    List<User> findByEmailContainingIgnoreCase(String email);
}