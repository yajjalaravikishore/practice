package com.pharmacy.dto;

import java.time.LocalDateTime;

public class ProductResponseDTO {
 
    private Long productId;
    private String productName;
    private double productOldPrice;
    private double price;
    private double discountPercent;     // calculated: ((oldPrice - price) / oldPrice) * 100
    private LocalDateTime purchaseDate;
    private LocalDateTime expiryDate;
    private LocalDateTime addDate;
    private int unit;
    private String stock;
    private String description;
    private String picture1Url;
    private String picture2Url;
    private String picture3Url;
    private String picture4Url;
    private String picture5Url;
    private String status;
    private Boolean isDealActive;
    private Boolean productReturn;
    private Boolean productExchange;
    private Integer returnDays;
 
    // Vendor info
    private Long vendorId;
    private String vendorName;         // firstName + lastName
    private String shopName;
    private String vendorStatus;       // PENDING, APPROVED etc
 
    // Category info
    private Long categoryId;
    private String categoryName;
    private String categoryUrl;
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
	public double getDiscountPercent() {
		return discountPercent;
	}
	public void setDiscountPercent(double discountPercent) {
		this.discountPercent = discountPercent;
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
	public LocalDateTime getAddDate() {
		return addDate;
	}
	public void setAddDate(LocalDateTime addDate) {
		this.addDate = addDate;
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
	public String getPicture1Url() {
		return picture1Url;
	}
	public void setPicture1Url(String picture1Url) {
		this.picture1Url = picture1Url;
	}
	public String getPicture2Url() {
		return picture2Url;
	}
	public void setPicture2Url(String picture2Url) {
		this.picture2Url = picture2Url;
	}
	public String getPicture3Url() {
		return picture3Url;
	}
	public void setPicture3Url(String picture3Url) {
		this.picture3Url = picture3Url;
	}
	public String getPicture4Url() {
		return picture4Url;
	}
	public void setPicture4Url(String picture4Url) {
		this.picture4Url = picture4Url;
	}
	public String getPicture5Url() {
		return picture5Url;
	}
	public void setPicture5Url(String picture5Url) {
		this.picture5Url = picture5Url;
	}
	public String getStatus() {
		return status;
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
	public Long getVendorId() {
		return vendorId;
	}
	public void setVendorId(Long vendorId) {
		this.vendorId = vendorId;
	}
	public String getVendorName() {
		return vendorName;
	}
	public void setVendorName(String vendorName) {
		this.vendorName = vendorName;
	}
	public String getShopName() {
		return shopName;
	}
	public void setShopName(String shopName) {
		this.shopName = shopName;
	}
	public String getVendorStatus() {
		return vendorStatus;
	}
	public void setVendorStatus(String vendorStatus) {
		this.vendorStatus = vendorStatus;
	}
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
    
    
}