package com.pharmacy.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity
public class Category {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long categoryId;
	@Column(nullable = false, name = "categoryName")
	private String categoryName;
	private String categoryUrl;
	@ManyToOne
    @JoinColumn(name = "subCategoryId")
    @JsonBackReference // For parent-child relationships
    private SubCategory subCategory;
//	@OneToMany(mappedBy = "category")
//    private List<Product> product;

//    @OneToMany(mappedBy = "category")
//    private List<Banner> banners;
    @Column(length = 2000)
//    private String subCategoryDescription;
	private String tagTitle;
	private String tagDescription;
	private String tagKeywords;
	private String status;
	
	private LocalDateTime timeStamp;
	
	 @PrePersist
	    @PreUpdate
	    protected void onSaveOrUpdate() {
	        this.timeStamp = LocalDateTime.now();
	    }
	 
	    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL)
	    @JsonManagedReference
	    private List<Product> products;

	 public Long getCategoryId() {
		 return categoryId;
	 }

	 public void setCategoryId(Long categoryId) {
		 this.categoryId = categoryId;
	 }

	 public String getCategoryName() {
		 return categoryName;
	 }

	 public void setCategoryName(String categoryName) {
		 this.categoryName = categoryName;
	 }

	 public String getCategoryUrl() {
		 return categoryUrl;
	 }

	 public void setCategoryUrl(String categoryUrl) {
		 this.categoryUrl = categoryUrl;
	 }

	 public SubCategory getSubCategory() {
		 return subCategory;
	 }

	 public void setSubCategory(SubCategory subCategory) {
		 this.subCategory = subCategory;
	 }

	
//	 public String getSubCategoryDescription() {
//		return subCategoryDescription;
//	}
//
//	 public void setSubCategoryDescription(String subCategoryDescription) {
//		 this.subCategoryDescription = subCategoryDescription;
//	 }

	 public String getTagTitle() {
		 return tagTitle;
	 }

	 public void setTagTitle(String tagTitle) {
		 this.tagTitle = tagTitle;
	 }

	 public String getTagDescription() {
		 return tagDescription;
	 }

	 public void setTagDescription(String tagDescription) {
		 this.tagDescription = tagDescription;
	 }

	 public String getTagKeywords() {
		 return tagKeywords;
	 }

	 public void setTagKeywords(String tagKeywords) {
		 this.tagKeywords = tagKeywords;
	 }

	 public String getStatus() {
		 return status;
	 }

	 public void setStatus(String status) {
		 this.status = status;
	 }

	 public LocalDateTime getTimeStamp() {
		 return timeStamp;
	 }

	 public void setTimeStamp(LocalDateTime timeStamp) {
		 this.timeStamp = timeStamp;
	 } 
	 

}