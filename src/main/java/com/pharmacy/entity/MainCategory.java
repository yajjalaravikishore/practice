package com.pharmacy.entity;

import java.time.LocalDateTime;
import java.util.List;



import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity
public class MainCategory {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long mainCategoryId;
	private String mainCategoryName;
	private String mainCategoryImageUrl;
	@Column(length = 2000) 
	private String mainCategoryDescription;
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
	 
	 @OneToMany(mappedBy = "mainCategory", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
		private List<SubCategory> subCategories;
	 
	 public MainCategory() {
	    }
	public MainCategory(Long mainCategoryId, String mainCategoryName,String mainCategoryImageUrl) {
		super();
		this.mainCategoryId = mainCategoryId;
		this.mainCategoryName = mainCategoryName;
		this.mainCategoryImageUrl = mainCategoryImageUrl;
	}

	public Long getMainCategoryId() {
		return mainCategoryId;
	}

	public void setMainCategoryId(Long mainCategoryId) {
		this.mainCategoryId = mainCategoryId;
	}

	public String getMainCategoryName() {
		return mainCategoryName;
	}

	public void setMainCategoryName(String mainCategoryName) {
		this.mainCategoryName = mainCategoryName;
	}

	public String getMainCategoryImageUrl() {
		return mainCategoryImageUrl;
	}

	public void setMainCategoryImageUrl(String mainCategoryImageUrl) {
		this.mainCategoryImageUrl = mainCategoryImageUrl;
	}

	public String getMainCategoryDescription() {
		return mainCategoryDescription;
	}

	public void setMainCategoryDescription(String mainCategoryDescription) {
		this.mainCategoryDescription = mainCategoryDescription;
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

	public LocalDateTime getTimeStamp() {
		return timeStamp;
	}

	public void setTimeStamp(LocalDateTime timeStamp) {
		this.timeStamp = timeStamp;
	}
	
	

}