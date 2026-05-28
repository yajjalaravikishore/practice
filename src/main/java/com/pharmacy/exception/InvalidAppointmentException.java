package com.pharmacy.exception;

// Business rule violation (outside shift, past date, etc.) (400 Bad Request)
public class InvalidAppointmentException extends RuntimeException {
    public InvalidAppointmentException(String message) {
        super(message);
    }
}