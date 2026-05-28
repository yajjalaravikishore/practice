package com.pharmacy.entity;

import java.time.LocalDateTime;
import java.util.List;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class SubCategory {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long subCategoryId;
	private String subCategoryName;
	
	@ManyToOne
    @JoinColumn(name = "main_category_id")
    @JsonIgnoreProperties("subCategories")
    private MainCategory mainCategory;
	
	@OneToMany(mappedBy = "subCategory", cascade = CascadeType.ALL)
    @JsonIgnoreProperties("subCategory")
    private List<Category> categories;
	
	private String subCategoryImageUrl;
    private LocalDateTime timeStamp;
    @Column(length = 2000) 
	private String subCategoryDescription;
	private String tagTitle;
	private String tagDescription;
	private String tagKeywords;
	private String status;
	public Long getSubCategoryId() {
		return subCategoryId;
	}
	public void setSubCategoryId(Long subCategoryId) {
		this.subCategoryId = subCategoryId;
	}
	public String getSubCategoryName() {
		return subCategoryName;
	}
	public void setSubCategoryName(String subCategoryName) {
		this.subCategoryName = subCategoryName;
	}
	public MainCategory getMainCategory() {
		return mainCategory;
	}
	public void setMainCategory(MainCategory mainCategory) {
		this.mainCategory = mainCategory;
	}
	public List<Category> getCategories() {
		return categories;
	}
	public void setCategories(List<Category> categories) {
		this.categories = categories;
	}
	public String getSubCategoryImageUrl() {
		return subCategoryImageUrl;
	}
	public void setSubCategoryImageUrl(String subCategoryImageUrl) {
		this.subCategoryImageUrl = subCategoryImageUrl;
	}
	public LocalDateTime getTimeStamp() {
		return timeStamp;
	}
	public void setTimeStamp(LocalDateTime timeStamp) {
		this.timeStamp = timeStamp;
	}
	public String getSubCategoryDescription() {
		return subCategoryDescription;
	}
	public void setSubCategoryDescription(String subCategoryDescription) {
		this.subCategoryDescription = subCategoryDescription;
	}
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
	
	

}