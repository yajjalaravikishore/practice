package com.pharmacy.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.Patient;

@Repository
public interface PatientRepository  extends JpaRepository<Patient,Long>{

	Optional<Patient> findByEmailAddress(String email);

	boolean existsByEmailAddress(String emailAddress);

	boolean existsByPhoneNumber(String phoneNumber);

}
