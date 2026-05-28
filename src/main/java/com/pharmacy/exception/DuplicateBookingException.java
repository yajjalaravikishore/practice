package com.pharmacy.exception;

// Same patient booking same doctor+date+time twice (409 Conflict)
public class DuplicateBookingException extends RuntimeException {
    public DuplicateBookingException(String message) {
        super(message);
    }
}