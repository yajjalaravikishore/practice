package com.pharmacy.Enum;

public enum Status {
   // PENDING, APPROVED, REJECTED, SUSPENDED
	     PENDING,      // Just booked, awaiting doctor confirmation
	    CONFIRMED,    // Doctor confirmed the appointment
	    COMPLETED,    // Appointment happened successfully
	    CANCELLED,    // Cancelled by patient or doctor
	    NO_SHOW,
	    APPROVED,
	    IN_PROGRESS
}
