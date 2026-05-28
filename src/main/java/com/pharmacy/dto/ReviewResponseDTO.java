package com.pharmacy.dto;

import java.time.LocalDateTime;

public class ReviewResponseDTO {

    private Long reviewId;
    private Long productId;
    private String productName;
    private Long patientId;
    private String patientName;
    private String title;
    private String text;
    private Integer rating;
    private String reviewImagePath;
    private String reviewVideoPath;
    private LocalDateTime reviewTime;
	public Long getReviewId() {
		return reviewId;
	}
	public void setReviewId(Long reviewId) {
		this.reviewId = reviewId;
	}
	public Long getProductId() {
		return productId;
	}
	public void setProductId(Long productId) {
		this.productId = productId;
	}
	public String getProductName() {
		return productName;
	}
	public void setProductName(String productName) {
		this.productName = productName;
	}
	public Long getPatientId() {
		return patientId;
	}
	public void setPatientId(Long patientId) {
		this.patientId = patientId;
	}
	public String getPatientName() {
		return patientName;
	}
	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}
	public String getTitle() {
		return title;
	}
	public void setTitle(String title) {
		this.title = title;
	}
	public String getText() {
		return text;
	}
	public void setText(String text) {
		this.text = text;
	}
	public Integer getRating() {
		return rating;
	}
	public void setRating(Integer rating) {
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

   
}