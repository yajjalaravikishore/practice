package com.pharmacy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.Product;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
 
    // All products for a specific vendor
    List<Product> findByVendor_Id(Long vendorId);
 
    // All products in a specific category
    List<Product> findByCategory_CategoryId(Long categoryId);
 
    // All products for a vendor in a specific category
    List<Product> findByVendor_IdAndCategory_CategoryId(Long vendorId, Long categoryId);
 
    // All active products (status = "ACTIVE")
    List<Product> findByStatus(String status);
 
    // All deal products for a vendor
    List<Product> findByVendor_IdAndIsDealActiveTrue(Long vendorId);
}
 
 