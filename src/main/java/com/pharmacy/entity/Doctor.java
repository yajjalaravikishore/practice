package com.pharmacy.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.pharmacy.Enum.Role;
import com.pharmacy.Enum.Status;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Doctor
{
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String profilePic;
	private String doctorId;
	private String firstName;
	private String lastName;
	private String password;
	private String reEnterpassword;
	private String departmentName;
	private String specialistName;
	private Double fees;
	private Long phoneNumber;
	private String email;
	private LocalDate dob;
	private String gender;
	private String languages;
	private String registrationNumber;
	private String about;
	private String address;
	private String country;
	private String state;
	private String city;
	//private String profileImage;
	@Enumerated(EnumType.STRING)   // ✅ saves as "VENDOR" string not integer
	private Role role=Role.DOCTOR;
	@Enumerated(EnumType.STRING)
	private Status status;
	private LocalDateTime registedAt;
	private LocalDateTime loginAt;
	private String resetPasswordToken;
	private LocalDateTime resetPasswordTokenExpirey;
	
	
	public Long getId()
	{
		return id;
	}
	
	public void setId(Long id)
	{
		this.id = id;
	}
	
	public String getProfilePic()
	{
		return profilePic;
	}
	
	public void setProfilePic(String profilePic)
	{
		this.profilePic = profilePic;
	}
	
	public String getDoctorId()
	{
		return doctorId;
	}
	
	public void setDoctorId(String doctorId)
	{
		this.doctorId = doctorId;
	}
	
	public String getFirstName()
	{
		return firstName;
	}
	
	public void setFirstName(String firstName)
	{
		this.firstName = firstName;
	}
	
	public String getLastName()
	{
		return lastName;
	}
	
	public void setLastName(String lastName)
	{
		this.lastName = lastName;
	}
	
	public String getDepartmentName()
	{
		return departmentName;
	}
	
	public void setDepartmentName(String departmentName)
	{
		this.departmentName = departmentName;
	}
	
	public String getSpecialistName()
	{
		return specialistName;
	}
	
	public void setSpecialistName(String specialistName)
	{
		this.specialistName = specialistName;
	}
	
	public Double getFees()
	{
		return fees;
	}
	
	public void setFees(Double fees)
	{
		this.fees = fees;
	}
	
	public Long getPhoneNumber()
	{
		return phoneNumber;
	}
	
	public void setPhoneNumber(Long phoneNumber)
	{
		this.phoneNumber = phoneNumber;
	}
	
	public String getEmail()
	{
		return email;
	}
	
	public void setEmail(String email)
	{
		this.email = email;
	}
	
	public LocalDate getDob()
	{
		return dob;
	}
	
	public void setDob(LocalDate dob)
	{
		this.dob = dob;
	}
	
	public String getGender()
	{
		return gender;
	}
	
	public void setGender(String gender)
	{
		this.gender = gender;
	}
	
	public String getLanguages()
	{
		return languages;
	}
	
	public void setLanguages(String languages)
	{
		this.languages = languages;
	}
	
	public String getRegistrationNumber()
	{
		return registrationNumber;
	}
	
	public void setRegistrationNumber(String registrationNumber)
	{
		this.registrationNumber = registrationNumber;
	}
	
	public String getAbout()
	{
		return about;
	}
	
	public void setAbout(String about)
	{
		this.about = about;
	}
	
	public String getAddress()
	{
		return address;
	}
	
	public void setAddress(String address)
	{
		this.address = address;
	}
	
	public String getCountry()
	{
		return country;
	}
	
	public void setCountry(String country)
	{
		this.country = country;
	}
	
	public String getState()
	{
		return state;
	}
	
	public void setState(String state)
	{
		this.state = state;
	}
	
	public String getCity()
	{
		return city;
	}
	
	public void setCity(String city)
	{
		this.city = city;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public LocalDateTime getRegistedAt() {
		return registedAt;
	}

	public void setRegistedAt(LocalDateTime registedAt) {
		this.registedAt = registedAt;
	}

	public LocalDateTime getLoginAt() {
		return loginAt;
	}

	public void setLoginAt(LocalDateTime loginAt) {
		this.loginAt = loginAt;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getReEnterpassword() {
		return reEnterpassword;
	}

	public void setReEnterpassword(String reEnterpassword) {
		this.reEnterpassword = reEnterpassword;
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

	public Status getStatus() {
		return status;
	}

	public void setStatus(Status status) {
		this.status = status;
	}

}