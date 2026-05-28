package com.pharmacy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.VendorAddress;

@Repository
public interface VendorAddressRepository extends JpaRepository<VendorAddress, Long>{
List<VendorAddress> findByVendorId(Long vendorId);
}