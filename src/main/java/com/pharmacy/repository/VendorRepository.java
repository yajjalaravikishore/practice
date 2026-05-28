package com.pharmacy.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.Enum.VendorStatus;
import com.pharmacy.entity.Vendor;

@Repository
public interface VendorRepository extends JpaRepository<Vendor,Long>{

	boolean existsByEmailAddress(String emailAddress);

	boolean existsByPhoneNumber(String phoneNumber);

	Optional<Vendor> findByEmailAddress(String email);
	
	 
    List<Vendor> findByStatus(VendorStatus status);
 

}
