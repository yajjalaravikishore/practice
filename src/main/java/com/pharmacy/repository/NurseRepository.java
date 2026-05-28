package com.pharmacy.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.Nurse;

@Repository
public interface NurseRepository extends JpaRepository<Nurse,Long> {
	 Optional<Nurse> findByEmailAddress(String emailAddress);
	    boolean existsByEmailAddress(String emailAddress);
	    boolean existsByPhoneNumber(String phoneNumber);
	    boolean existsByRegistrationNumber(String registrationNumber);
		List<Nurse> findByDepartment(String departmentName);
		List<Nurse> findByNurseIdIn(List<String> additionalInfoNurseIds);
		
		//Bugs
		
		//nurseId Duplcate
		boolean existsByNurseId(String nurseId);
		
		//nurse GetAll
		List<Nurse> findAllByOrderByIdDesc();

}
