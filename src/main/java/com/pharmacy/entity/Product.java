package com.pharmacy.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Product {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long productId;
	private String productName;
	private double productOldPrice;
	private double price;
	private double discountPercent;
	private LocalDateTime purchaseDate;
	private LocalDateTime expiryDate;
	private LocalDateTime addDate;
	private int unit;
	private String stock;
	@Column(columnDefinition = "TEXT")
	private String description;
	@Column(name = "picture1url")
    private String picture1Url;
 
    @Column(name = "picture2url")
    private String picture2Url;
 
    @Column(name = "picture3url")
    private String picture3Url;
 
    @Column(name = "picture4url")
    private String picture4Url;
 
    @Column(name = "picture5url")
    private String picture5Url;
	
	private String status;
	@Column(name = "is_deal_active")
	private Boolean  isDealActive = false;

	private Boolean productReturn=false;
	
	private Boolean productExchange=false;
    
	private Integer returnDays;
	
	@ManyToOne
	@JoinColumn(name = "vendor_id", nullable = false)
	private Vendor vendor;

	@ManyToOne
	@JoinColumn(name = "category_id", nullable = false)
	@JsonBackReference
	private Category category;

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

	public Vendor getVendor() {
		return vendor;
	}

	public void setVendor(Vendor vendor) {
		this.vendor = vendor;
	}

	public Category getCategory() {
		return category;
	}

	public void setCategory(Category category) {
		this.category = category;
	}

	public double getDiscountPercent() {
		return discountPercent;
	}

	public void setDiscountPercent(double discountPercent) {
		this.discountPercent = discountPercent;
	}
	
	
	
}
