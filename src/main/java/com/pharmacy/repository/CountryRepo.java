package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pharmacy.entity.Country;


public interface CountryRepo extends JpaRepository<Country,Long> {

}