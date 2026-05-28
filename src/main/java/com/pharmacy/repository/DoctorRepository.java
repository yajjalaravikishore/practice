package com.pharmacy.repository;

import com.pharmacy.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByPhoneNumber(Long phoneNumber);
	//Doctor findByEmailAddress(String emailAddress);
	List<Doctor> findByDepartmentName(String departmentName);
	Optional<Doctor> findByDoctorId(Long doctorId);
	List<Doctor> findByDoctorIdIn(List<String> additionalInfoDoctorIds);
}