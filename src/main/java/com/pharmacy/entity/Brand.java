package com.pharmacy.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Brand {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long brandId;
	private String brandName;
	private String brandDescription;
	private String brandURL;
    private Double brandDiscount;
    
    
	public Long getBrandId() {
		return brandId;
	}
	public void setBrandId(Long brandId) {
		this.brandId = brandId;
	}
	public String getBrandName() {
		return brandName;
	}
	public void setBrandName(String brandName) {
		this.brandName = brandName;
	}
	public String getBrandDescription() {
		return brandDescription;
	}
	public void setBrandDescription(String brandDescription) {
		this.brandDescription = brandDescription;
	}
	public String getBrandURL() {
		return brandURL;
	}
	public void setBrandURL(String brandURL) {
		this.brandURL = brandURL;
	}
	public Double getBrandDiscount() {
		return brandDiscount;
	}
	public void setBrandDiscount(Double brandDiscount) {
		this.brandDiscount = brandDiscount;
	} 
    
    

}