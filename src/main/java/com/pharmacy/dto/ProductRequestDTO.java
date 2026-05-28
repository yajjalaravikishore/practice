package com.pharmacy.dto;

import java.time.LocalDateTime;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ProductRequestDTO {
 
    @NotNull(message = "Vendor ID is required")
    private Long vendorId;          // Only vendor can add product
 
    @NotNull(message = "Category ID is required")
    private Long categoryId;
 
    @NotBlank(message = "Product name is required")
    private String productName;
 
    @Min(value = 0, message = "Old price cannot be negative")
    private double productOldPrice;
 
    @Min(value = 0, message = "Price cannot be negative")
    private double price;
 
    private LocalDateTime purchaseDate;
    private LocalDateTime expiryDate;
 
    @Min(value = 0, message = "Unit cannot be negative")
    private int unit;
 
    private String stock;
 
    @Size(max = 5000, message = "Description cannot exceed 5000 characters")
    private String description;
 
    private MultipartFile picture1Url;
    private MultipartFile picture2Url;
    private MultipartFile picture3Url;
    private MultipartFile picture4Url;
    private MultipartFile picture5Url;
 
    private String status;
    private Boolean isDealActive = false;
    private Boolean productReturn = false;
    private Boolean productExchange = false;
    private Integer returnDays;
	private double discountPercent;

	public Long getVendorId() {
		return vendorId;
	}
	public void setVendorId(Long vendorId) {
		this.vendorId = vendorId;
	}
	public Long getCategoryId() {
		return categoryId;
	}
	public void setCategoryId(Long categoryId) {
		this.categoryId = categoryId;
	}
	public String getProductName() {
		return productName;
	}
	public void setProductName(String productName) {
		this.productName = productName;
	}
	public double getProductOldPrice() {
		return productOldPrice;
	}
	public void setProductOldPrice(double productOldPrice) {
		this.productOldPrice = productOldPrice;
	}
	public double getPrice() {
		return price;
	}
	public void setPrice(double price) {
		this.price = price;
	}
	public LocalDateTime getPurchaseDate() {
		return purchaseDate;
	}
	public void setPurchaseDate(LocalDateTime purchaseDate) {
		this.purchaseDate = purchaseDate;
	}
	public LocalDateTime getExpiryDate() {
		return expiryDate;
	}
	public void setExpiryDate(LocalDateTime expiryDate) {
		this.expiryDate = expiryDate;
	}
	public int getUnit() {
		return unit;
	}
	public void setUnit(int unit) {
		this.unit = unit;
	}
	public String getStock() {
		return stock;
	}
	public void setStock(String stock) {
		this.stock = stock;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
//	public String getPicture1Url() {
//		return picture1Url;
//	}
//	public void setPicture1Url(String picture1Url) {
//		this.picture1Url = picture1Url;
//	}
//	public String getPicture2Url() {
//		return picture2Url;
//	}
//	public void setPicture2Url(String picture2Url) {
//		this.picture2Url = picture2Url;
//	}
//	public String getPicture3Url() {
//		return picture3Url;
//	}
//	public void setPicture3Url(String picture3Url) {
//		this.picture3Url = picture3Url;
//	}
//	public String getPicture4Url() {
//		return picture4Url;
//	}
//	public void setPicture4Url(String picture4Url) {
//		this.picture4Url = picture4Url;
//	}
//	public String getPicture5Url() {
//		return picture5Url;
//	}
//	public void setPicture5Url(String picture5Url) {
//		this.picture5Url = picture5Url;
//	}
	
	
	public String getStatus() {
		return status;
	}
	public MultipartFile getPicture1Url() {
		return picture1Url;
	}
	public void setPicture1Url(MultipartFile picture1Url) {
		this.picture1Url = picture1Url;
	}
	public MultipartFile getPicture2Url() {
		return picture2Url;
	}
	public void setPicture2Url(MultipartFile picture2Url) {
		this.picture2Url = picture2Url;
	}
	public MultipartFile getPicture3Url() {
		return picture3Url;
	}
	public void setPicture3Url(MultipartFile picture3Url) {
		this.picture3Url = picture3Url;
	}
	public MultipartFile getPicture4Url() {
		return picture4Url;
	}
	public void setPicture4Url(MultipartFile picture4Url) {
		this.picture4Url = picture4Url;
	}
	public MultipartFile getPicture5Url() {
		return picture5Url;
	}
	public void setPicture5Url(MultipartFile picture5Url) {
		this.picture5Url = picture5Url;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public Boolean getIsDealActive() {
		return isDealActive;
	}
	public void setIsDealActive(Boolean isDealActive) {
		this.isDealActive = isDealActive;
	}
	public Boolean getProductReturn() {
		return productReturn;
	}
	public void setProductReturn(Boolean productReturn) {
		this.productReturn = productReturn;
	}
	public Boolean getProductExchange() {
		return productExchange;
	}
	public void setProductExchange(Boolean productExchange) {
		this.productExchange = productExchange;
	}
	public Integer getReturnDays() {
		return returnDays;
	}
	public void setReturnDays(Integer returnDays) {
		this.returnDays = returnDays;
	}
	public double getDiscountPercent() {
		return discountPercent;
	}
	public void setDiscountPercent(double discountPercent) {
		this.discountPercent = discountPercent;
	}
    
    
}
 
    // ── Getters & Setters ────────────────────────────────────────────────
 