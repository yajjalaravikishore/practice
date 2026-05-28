package com.pharmacy.repository;

import com.pharmacy.entity.RatingAndReviews;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

	
	@Repository
	public interface RatingAndReviewsRepository extends JpaRepository<RatingAndReviews, Long> {

	    // ✔ Product uses productId
	    List<RatingAndReviews> findByProduct_ProductId(Long productId);

	    // ✔ Patient uses id
	    List<RatingAndReviews> findByPatient_Id(Long patientId);
	    
	    //List<RatingAndReviews> findByPatient_Id(Long patientId);
	}
