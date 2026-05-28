package com.pharmacy.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.NurseAddress;

@Repository
public interface NurseAddressRepository extends JpaRepository<NurseAddress, Long> {
List<NurseAddress> findByNurseId(Long nurseId);
}