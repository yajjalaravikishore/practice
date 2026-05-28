package com.pharmacy.exception;

// Slot already booked by another patient (409 Conflict)
public class SlotAlreadyBookedException extends RuntimeException {
    public SlotAlreadyBookedException(String message) {
        super(message);
    }
}