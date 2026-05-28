package com.pharmacy.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalTime;
public class AppointmentRequestDTO {

    @NotNull(message = "Patient ID is required")
    private Long patientId;

    @NotNull(message = "Doctor ID is required")
    private Long doctorId;

    @NotBlank(message = "Gender is required")
    @Pattern(regexp = "^(Male|Female|Other)$", message = "Gender must be Male, Female, or Other")
    private String gender;

    @Min(value = 0, message = "Age cannot be negative")
    @Max(value = 120, message = "Age cannot exceed 120")
    private int age;

    @NotNull(message = "Appointment date is required")
    @FutureOrPresent(message = "Appointment date cannot be in the past")
    private LocalDate date;

    @NotNull(message = "Appointment time is required")
    private LocalTime time;

    @NotBlank(message = "Reason for visit is required")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    private String notes;
    
    private String mode;

    private String paymentMethod;
    
    public Long getPatientId() { 
    	return patientId; 
    	}
    public void setPatientId(Long patientId) { 
    	this.patientId = patientId; 
    	}
    public Long getDoctorId() {
    	return doctorId; 
    	}
    public void setDoctorId(Long doctorId) {
    	this.doctorId = doctorId;
    	}
    public String getGender() { 
    	return gender; 
    	}
    public void setGender(String gender) { 
    	this.gender = gender;
    	}
    public int getAge() { 
    	return age; 
    	}
    public void setAge(int age) { 
    	this.age = age; 
    	}
    public LocalDate getDate() {
    	return date; 
    	}
    public void setDate(LocalDate date) {
    	this.date = date; 
    	}
    public LocalTime getTime() {
    	return time; 
    	}
    public void setTime(LocalTime time) {
    	this.time = time; 
    	}
    public String getReason() {
    	return reason;
    	}
    public void setReason(String reason) { 
    	this.reason = reason;
    	}
    public String getNotes() { 
    	return notes; 
    	}
    public void setNotes(String notes) { 
    	this.notes = notes; 
    	}
	public String getMode() {
		return mode;
    	}
	public void setMode(String mode) {
		this.mode = mode;
	    }
	public String getPaymentMethod() {
		return paymentMethod;
	}
	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}  
	
}