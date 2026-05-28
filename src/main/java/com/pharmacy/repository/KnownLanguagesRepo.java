package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pharmacy.entity.KnownLanguages;


public interface KnownLanguagesRepo extends JpaRepository<KnownLanguages,Long> {

}