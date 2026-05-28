package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.Specialist;

@Repository
public interface SpecialistRepository extends JpaRepository<Specialist, Long>
{
	boolean existsBySpecialistName(String specialistName);
}