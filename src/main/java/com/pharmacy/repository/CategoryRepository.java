package com.pharmacy.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pharmacy.entity.Category;

public interface CategoryRepository extends JpaRepository<Category,Long> {

	Category save(Category category);
	
	  List<Category> findBySubCategory_SubCategoryId(Long subCategoryId);
	  
	    List<Category> findByStatus(String status);

		//Optional<Category> findByCategoryNameIgnoreCase(String categoryName);
		
		 @Query("SELECT c FROM Category c LEFT JOIN FETCH c.products WHERE LOWER(c.categoryName)=LOWER(:categoryName)")
		    Optional<Category> findByCategoryNameWithProducts(
		            @Param("categoryName") String categoryName);

}