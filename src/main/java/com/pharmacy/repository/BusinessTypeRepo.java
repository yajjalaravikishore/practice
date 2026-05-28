package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pharmacy.entity.BusinessType;


public interface BusinessTypeRepo extends JpaRepository<BusinessType,Long> {

}