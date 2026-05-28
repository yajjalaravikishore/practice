package com.pharmacy.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.pharmacy.Enum.Role;
import com.pharmacy.Enum.Status;
import com.pharmacy.Enum.VendorStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;


@Entity
public class Vendor {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long id;
	
	private String firstName;
	private String lastName;
	private String gstNumber;
	private String businessType;
	private String phoneNumber;
	private String educationQualification;
//	@NotBlank(message = "Email is required")
//	@Email(message = "Enter a valid email address")
//	@Pattern(
//	    regexp = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$",
//	    message = "Enter a valid email address (e.g. example@gmail.com)"
//	)
	private String emailAddress;
//	@NotBlank
//    @Size(min = 8, message = "Password must be at least 8 characters")
//	@Pattern(
//		    regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
//		    message = "Password must contain at least one uppercase, one lowercase, one number and one special character"
//		)
	private String password;
//	@NotBlank
//    @Size(min = 8, message = "RePassword must be at least 8 characters")
//	@Pattern(
//		    regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
//		    message = "Password must contain at least one uppercase, one lowercase, one number and one special character"
//		)
	private String reEnterPassword;
	private String productCategory;
	private String language;
	private String shopName;
	private String certificates;
	private String photo;
	@Column(columnDefinition = "TEXT")
	private String about;
	private String profileImage;
	@Enumerated(EnumType.STRING)
	private VendorStatus status = VendorStatus.PENDING;
    private Boolean isActive = true;
    @CreationTimestamp
	private LocalDateTime createdAt;
	@UpdateTimestamp
	private LocalDateTime LogindAt;
	
	@Enumerated(EnumType.STRING)   // ✅ saves as "VENDOR" string not integer
	private Role role = Role.VENDOR;
	
	
	private String resetPasswordToken;
	private LocalDateTime resetPasswordTokenExpirey;
	public Vendor() {
		super();
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getFirstName() {
		return firstName;
	}
	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}
	public String getLastName() {
		return lastName;
	}
	public void setLastName(String lastName) {
		this.lastName = lastName;
	}
	public String getGstNumber() {
		return gstNumber;
	}
	public void setGstNumber(String gstNumber) {
		this.gstNumber = gstNumber;
	}
	public String getBusinessType() {
		return businessType;
	}
	public void setBusinessType(String businessType) {
		this.businessType = businessType;
	}
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getEducationQualification() {
		return educationQualification;
	}
	public void setEducationQualification(String educationQualification) {
		this.educationQualification = educationQualification;
	}
	public String getEmailAddress() {
		return emailAddress;
	}
	public void setEmailAddress(String emailAddress) {
		this.emailAddress = emailAddress;
	}
	public String getProductCategory() {
		return productCategory;
	}
	public void setProductCategory(String productCategory) {
		this.productCategory = productCategory;
	}
	public String getLanguage() {
		return language;
	}
	public void setLanguage(String language) {
		this.language = language;
	}
	public String getShopName() {
		return shopName;
	}
	public void setShopName(String shopName) {
		this.shopName = shopName;
	}
	public String getCertificates() {
		return certificates;
	}
	public void setCertificates(String certificates) {
		this.certificates = certificates;
	}
	public String getPhoto() {
		return photo;
	}
	public void setPhoto(String photo) {
		this.photo = photo;
	}
	public String getAbout() {
		return about;
	}
	public void setAbout(String about) {
		this.about = about;
	}
	public String getProfileImage() {
		return profileImage;
	}
	public void setProfileImage(String profileImage) {
		this.profileImage = profileImage;
	}
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getReEnterPassword() {
		return reEnterPassword;
	}
	public void setReEnterPassword(String reEnterPassword) {
		this.reEnterPassword = reEnterPassword;
	}
	public VendorStatus getStatus() {
		return status;
	}
	public void setStatus(VendorStatus status) {
		this.status = status;
	}
	public Boolean getIsActive() {
		return isActive;
	}
	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}
	public LocalDateTime getLogindAt() {
		return LogindAt;
	}
	public void setLogindAt(LocalDateTime logindAt) {
		LogindAt = logindAt;
	}
	public Role getRole() {
		return role;
	}
	public void setRole(Role role) {
		this.role = role;
	}
	public String getResetPasswordToken() {
		return resetPasswordToken;
	}
	public void setResetPasswordToken(String resetPasswordToken) {
		this.resetPasswordToken = resetPasswordToken;
	}
	public LocalDateTime getResetPasswordTokenExpirey() {
		return resetPasswordTokenExpirey;
	}
	public void setResetPasswordTokenExpirey(LocalDateTime resetPasswordTokenExpirey) {
		this.resetPasswordTokenExpirey = resetPasswordTokenExpirey;
	}
	
}
