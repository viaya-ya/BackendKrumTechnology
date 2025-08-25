package com.example.demo.repository;

import com.example.demo.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long>, JpaSpecificationExecutor<Address> {
    List<Address> findByRegionContainingIgnoreCase(String region);
    List<Address> findByCityContainingIgnoreCase(String city);
    List<Address> findByStreetContainingIgnoreCase(String street);
}