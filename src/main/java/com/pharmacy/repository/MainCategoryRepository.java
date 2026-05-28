package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.MainCategory;

@Repository
public interface MainCategoryRepository extends JpaRepository<MainCategory,Long> {

}