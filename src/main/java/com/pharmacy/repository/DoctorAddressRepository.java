package com.pharmacy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.DoctorAddress;

@Repository
public interface DoctorAddressRepository extends JpaRepository<DoctorAddress, Long>{

	List<DoctorAddress> findByDoctorId(Long doctorId);

}