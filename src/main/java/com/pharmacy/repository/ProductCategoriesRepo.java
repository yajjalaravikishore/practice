package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pharmacy.entity.ProductCategories;


public interface ProductCategoriesRepo extends JpaRepository<ProductCategories,Long> {

}