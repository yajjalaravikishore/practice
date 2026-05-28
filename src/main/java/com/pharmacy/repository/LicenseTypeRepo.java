package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pharmacy.entity.LicenseType;

public interface LicenseTypeRepo extends JpaRepository<LicenseType,Long> {

}