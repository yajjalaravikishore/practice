package com.pharmacy.dto;

import java.time.LocalDate;

import org.springframework.web.multipart.MultipartFile;

import com.pharmacy.Enum.Role;
import com.pharmacy.Enum.Status;

import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PatientRegistrationDto {

	
	    @NotBlank(message = "First name is required")
		private String firstName;
	    @NotBlank(message = "Last name is required")
		private String lastName;
	    @NotBlank(message = "department is required")
		private String department;
	  //  @NotBlank(message = "language is required")
		private String language;
		private LocalDate diseaseStartDate;
		private String bloodgroup;

		private String emergencyContactNumber;

		@NotBlank(message = "Phone is required")
	    @Pattern(regexp = "^[6-9]\\d{9}$", message = "Enter valid 10-digit phone number")
		private String phoneNumber;
		 @NotBlank(message = "Email is required")
		    @Email(message = "Enter a valid email address")
		    @Pattern(
		        regexp = "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$",
		        message = "Enter a valid email (e.g. example@gmail.com)"
		    )
		private String emailAddress;
		  @NotBlank(message = "Password is required")
		    @Size(min = 8, message = "Password must be at least 8 characters")
		    @Pattern(
		        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
		        message = "Password must contain uppercase, lowercase, number and special character"
		    )
		private String password;
		    @NotBlank(message = "Confirm password is required") 
		private String reEnteredPassword;
	    private LocalDate dob;
		private String gender;
		private String currentMedications;
		private String address;
		private String reasonForConsultation;
		@Enumerated(EnumType.STRING)   // ✅ saves as "VENDOR" string not integer
		private Role role=Role.NURSE;
		private Status status;
		private MultipartFile profileImage;
		private MultipartFile file;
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
		public String getDepartment() {
			return department;
		}
		public void setDepartment(String department) {
			this.department = department;
		}
		public String getLanguage() {
			return language;
		}
		public void setLanguage(String language) {
			this.language = language;
		}
		public LocalDate getDiseaseStartDate() {
			return diseaseStartDate;
		}
		public void setDiseaseStartDate(LocalDate diseaseStartDate) {
			this.diseaseStartDate = diseaseStartDate;
		}
		public String getBloodgroup() {
			return bloodgroup;
		}
		public void setBloodgroup(String bloodgroup) {
			this.bloodgroup = bloodgroup;
		}
		public String getEmergencyContactNumber() {
			return emergencyContactNumber;
		}
		public void setEmergencyContactNumber(String emergencyContactNumber) {
			this.emergencyContactNumber = emergencyContactNumber;
		}
		public String getPhoneNumber() {
			return phoneNumber;
		}
		public void setPhoneNumber(String phoneNumber) {
			this.phoneNumber = phoneNumber;
		}
		public String getEmailAddress() {
			return emailAddress;
		}
		public void setEmailAddress(String emailAddress) {
			this.emailAddress = emailAddress;
		}
		public String getPassword() {
			return password;
		}
		public void setPassword(String password) {
			this.password = password;
		}
		public String getReEnteredPassword() {
			return reEnteredPassword;
		}
		public void setReEnteredPassword(String reEnteredPassword) {
			this.reEnteredPassword = reEnteredPassword;
		}
		public LocalDate getDob() {
			return dob;
		}
		public void setDob(LocalDate dob) {
			this.dob = dob;
		}
		public String getGender() {
			return gender;
		}
		public void setGender(String gender) {
			this.gender = gender;
		}
		public String getCurrentMedications() {
			return currentMedications;
		}
		public void setCurrentMedications(String currentMedications) {
			this.currentMedications = currentMedications;
		}
		public String getAddress() {
			return address;
		}
		public void setAddress(String address) {
			this.address = address;
		}
		public String getReasonForConsultation() {
			return reasonForConsultation;
		}
		public void setReasonForConsultation(String reasonForConsultation) {
			this.reasonForConsultation = reasonForConsultation;
		}
		public Role getRole() {
			return role;
		}
		public void setRole(Role role) {
			this.role = role;
		}
		public Status getStatus() {
			return status;
		}
		public void setStatus(Status status) {
			this.status = status;
		}
		public MultipartFile getProfileImage() {
			return profileImage;
		}
		public void setProfileImage(MultipartFile profileImage) {
			this.profileImage = profileImage;
		}
		public MultipartFile getFile() {
			return file;
		}
		public void setFile(MultipartFile file) {
			this.file = file;
		}
		
		

}
