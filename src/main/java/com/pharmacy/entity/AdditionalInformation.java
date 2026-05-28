package com.pharmacy.entity;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

@Entity
public class AdditionalInformation {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long Id;
	
//	@ManyToOne
//	@JoinColumn(name="doctor_id")
//	private Doctor doctor;
	
	@OneToOne
    @JoinColumn(name = "doctor_id")
    private Doctor doctor;
	
	//Timing Details
	private String shiftType;
	private LocalTime startTime;
	private LocalTime endTime;
	private Double consultDuration;
	
	//Education Details
	private String instituteName;
	private String qualification;
	private LocalDate eduStartYear;
	private LocalDate eduEndYear;
	private Double courseDuration;
	private Double percentage;
	
	//Medical License Details
	private String medicalLicenseNumber;
	private String licenseIssuingAuthority;
	private String licenseType;
	private LocalDate licExpirationDate;
	private String verficationDocuments;
	
	//IdentificationDetails
	private Long aadharNumber;
	private String panCard;
	private String otherDocuments;
	private String uploadAadhar;
	private String uploadPAN;
	private String uploadOtherDocs;
	
	//Experience
	private String hospitalName;
	private Double noOfYears;
	private LocalDate expStartDate;
	private LocalDate expEndDate;
	
	private String mode;
	private double fee;
	
	
//	 //Social Media
//    private String facebook;
//    private String twitter;
//    private String linkedin;
//    private String instagram;
//
//    //Membership   
//    private String membershipTitle;
//    private LocalDate membershipYear;
//    private String membershipDescription;
//
//    //Awards
//    private String awardTitle;
//    private LocalDate awardYear;
//    private String awardDescription;
    
//	//Social Media
//	private String facebook;
//	private String twitter;
//	private String linkedIn;
//	private String instagram;
//	
//	//membership
//	private String title;
//	private LocalDate memStartyear;
//	private LocalDate memEndYear;
//	private String description;
//	
//	//Awards
//	private String awardTitle;
//	private String awardYear;
//	private String awardDescription;
	public Long getId() {
		return Id;
	}
	public void setId(Long id) {
		Id = id;
	}
	public Doctor getDoctor() {
		return doctor;
	}
	public void setDoctor(Doctor doctor) {
		this.doctor = doctor;
	}
	public String getShiftType() {
		return shiftType;
	}
	public void setShiftType(String shiftType) {
		this.shiftType = shiftType;
	}
	public LocalTime getStartTime() {
		return startTime;
	}
	public void setStartTime(LocalTime startTime) {
		this.startTime = startTime;
	}
	public LocalTime getEndTime() {
		return endTime;
	}
	public void setEndTime(LocalTime endTime) {
		this.endTime = endTime;
	}
	public Double getConsultDuration() {
		return consultDuration;
	}
	public void setConsultDuration(Double consultDuration) {
		this.consultDuration = consultDuration;
	}
	public String getInstituteName() {
		return instituteName;
	}
	public void setInstituteName(String instituteName) {
		this.instituteName = instituteName;
	}
	public String getQualification() {
		return qualification;
	}
	public void setQualification(String qualification) {
		this.qualification = qualification;
	}
	public LocalDate getEduStartYear() {
		return eduStartYear;
	}
	public void setEduStartYear(LocalDate eduStartYear) {
		this.eduStartYear = eduStartYear;
	}
	public LocalDate getEduEndYear() {
		return eduEndYear;
	}
	public void setEduEndYear(LocalDate eduEndYear) {
		this.eduEndYear = eduEndYear;
	}
	public Double getCourseDuration() {
		return courseDuration;
	}
	public void setCourseDuration(Double courseDuration) {
		this.courseDuration = courseDuration;
	}
	public Double getPercentage() {
		return percentage;
	}
	public void setPercentage(Double percentage) {
		this.percentage = percentage;
	}
	public String getMedicalLicenseNumber() {
		return medicalLicenseNumber;
	}
	public void setMedicalLicenseNumber(String medicalLicenseNumber) {
		this.medicalLicenseNumber = medicalLicenseNumber;
	}
	public String getLicenseIssuingAuthority() {
		return licenseIssuingAuthority;
	}
	public void setLicenseIssuingAuthority(String licenseIssuingAuthority) {
		this.licenseIssuingAuthority = licenseIssuingAuthority;
	}
	public String getLicenseType() {
		return licenseType;
	}
	public void setLicenseType(String licenseType) {
		this.licenseType = licenseType;
	}
	public LocalDate getLicExpirationDate() {
		return licExpirationDate;
	}
	public void setLicExpirationDate(LocalDate licExpirationDate) {
		this.licExpirationDate = licExpirationDate;
	}
	public String getVerficationDocuments() {
		return verficationDocuments;
	}
	public void setVerficationDocuments(String verficationDocuments) {
		this.verficationDocuments = verficationDocuments;
	}
	public Long getAadharNumber() {
		return aadharNumber;
	}
	public void setAadharNumber(Long aadharNumber) {
		this.aadharNumber = aadharNumber;
	}
	public String getPanCard() {
		return panCard;
	}
	public void setPanCard(String panCard) {
		this.panCard = panCard;
	}
	public String getOtherDocuments() {
		return otherDocuments;
	}
	public void setOtherDocuments(String otherDocuments) {
		this.otherDocuments = otherDocuments;
	}
	public String getUploadAadhar() {
		return uploadAadhar;
	}
	public void setUploadAadhar(String uploadAadhar) {
		this.uploadAadhar = uploadAadhar;
	}
	public String getUploadPAN() {
		return uploadPAN;
	}
	public void setUploadPAN(String uploadPAN) {
		this.uploadPAN = uploadPAN;
	}
	public String getUploadOtherDocs() {
		return uploadOtherDocs;
	}
	public void setUploadOtherDocs(String uploadOtherDocs) {
		this.uploadOtherDocs = uploadOtherDocs;
	}
	public String getHospitalName() {
		return hospitalName;
	}
	public void setHospitalName(String hospitalName) {
		this.hospitalName = hospitalName;
	}
	public Double getNoOfYears() {
		return noOfYears;
	}
	public void setNoOfYears(Double noOfYears) {
		this.noOfYears = noOfYears;
	}
	public LocalDate getExpStartDate() {
		return expStartDate;
	}
	public void setExpStartDate(LocalDate expStartDate) {
		this.expStartDate = expStartDate;
	}
	public LocalDate getExpEndDate() {
		return expEndDate;
	}
	public void setExpEndDate(LocalDate expEndDate) {
		this.expEndDate = expEndDate;
	}
	public String getMode() {
		return mode;
	}
	public void setMode(String mode) {
		this.mode = mode;
	}
	public double getFee() {
		return fee;
	}
	public void setFee(double fee) {
		this.fee = fee;
	}

	
	
}