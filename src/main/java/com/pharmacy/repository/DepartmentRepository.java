package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.Department;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long>
{
    boolean existsByDepartmentName(String departmentName);
}