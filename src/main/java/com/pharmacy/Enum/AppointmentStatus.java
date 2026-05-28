package com.pharmacy.Enum;

public enum AppointmentStatus {
    PENDING,      // Just booked, awaiting doctor confirmation
    CONFIRMED,    // Doctor confirmed the appointment
    COMPLETED,    // Appointment happened successfully
    CANCELLED,    // Cancelled by patient or doctor
    NO_SHOW       // Patient did not show up
}