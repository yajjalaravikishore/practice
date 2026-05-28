package com.pharmacy.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class NurseAppointment {
	
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "patient_id")
    private Patient patient;
    
    // RELATION WITH NURSE ENTITY
    @ManyToOne
    @JoinColumn(name = "nurse_id")
    private Nurse nurse;
    
    private String fees;
    
    private String mode;
    
    private LocalDateTime startConsulting;
    private LocalDateTime endConsulting;
    
    private String status;
    
    private String reason;
    
    private String notes;
    
    private String gender;
    
    private int age;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Patient getPatient() {
		return patient;
	}

	public void setPatient(Patient patient) {
		this.patient = patient;
	}

	public Nurse getNurse() {
		return nurse;
	}

	public void setNurse(Nurse nurse) {
		this.nurse = nurse;
	}
	public String getFees() {
		return fees;
	}

	public void setFees(String fees) {
		this.fees = fees;
	}

	public String getMode() {
		return mode;
	}

	public void setMode(String mode) {
		this.mode = mode;
	}

	public LocalDateTime getStartConsulting() {
		return startConsulting;
	}

	public void setStartConsulting(LocalDateTime startConsulting) {
		this.startConsulting = startConsulting;
	}

	public LocalDateTime getEndConsulting() {
		return endConsulting;
	}

	public void setEndConsulting(LocalDateTime endConsulting) {
		this.endConsulting = endConsulting;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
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

    
}