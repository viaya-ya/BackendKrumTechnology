package com.example.demo.repository;

import com.example.demo.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface AddressRepository extends JpaRepository<Address, String>, JpaSpecificationExecutor<Address> {
    @Query("SELECT a FROM Address a WHERE a.id NOT IN (SELECT u.address.id FROM User u WHERE u.address IS NOT NULL)")
    List<Address> findAddressesWithoutUser();

    List<Address> findByRegionContainingIgnoreCase(String region);
    List<Address> findByCityContainingIgnoreCase(String city);
    List<Address> findByStreetContainingIgnoreCase(String street);
}