package com.pharmacy.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pharmacy.entity.Doctor;
import com.pharmacy.entity.Socialmedia;

public interface SocialmediaRepository extends JpaRepository<Socialmedia,Long> {

	Optional<Socialmedia> findByDoctorId(Long doctorId);

}
