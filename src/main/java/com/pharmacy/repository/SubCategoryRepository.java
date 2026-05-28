package com.pharmacy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pharmacy.entity.Category;
import com.pharmacy.entity.SubCategory;


@Repository
public interface SubCategoryRepository extends JpaRepository<SubCategory, Long> {

	SubCategory save(Category category);

}