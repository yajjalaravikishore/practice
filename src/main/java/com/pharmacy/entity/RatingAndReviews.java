package com.pharmacy.entity;

import java.time.LocalDateTime;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
@Entity
public class RatingAndReviews {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	
    private Long reviewId;
	@ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    
    private Product product;

    @ManyToOne
    @JoinColumn(name = "patient_id", nullable = true)
    private Patient Patient;

    private String text;

    private int rating;

    private LocalDateTime reviewTime;
    
    private String reviewImagePath;  
    
    private String reviewVideoPath;  
    
    private String title;
    
	public Long getReviewId() {
		return reviewId;
	}

	public void setReviewId(Long reviewId) {
		this.reviewId = reviewId;
	}

	public Product getProduct() {
		return product;
	}

	public void setProduct(Product product) {
		this.product = product;
	}

	

	public Patient getPatient() {
		return Patient;
	}

	public void setPatient(Patient patient) {
		Patient = patient;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public int getRating() {
		return rating;
	}

	public void setRating(int rating) {
		this.rating = rating;
	}

	public String getReviewImagePath() {
		return reviewImagePath;
	}

	public void setReviewImagePath(String reviewImagePath) {
		this.reviewImagePath = reviewImagePath;
	}

	public String getReviewVideoPath() {
		return reviewVideoPath;
	}

	public void setReviewVideoPath(String reviewVideoPath) {
		this.reviewVideoPath = reviewVideoPath;
	}

	public LocalDateTime getReviewTime() {
		return reviewTime;
	}

	public void setReviewTime(LocalDateTime reviewTime) {
		this.reviewTime = reviewTime;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}
	
}
