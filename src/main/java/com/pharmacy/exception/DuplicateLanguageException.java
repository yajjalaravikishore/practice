package com.pharmacy.exception;

public class DuplicateLanguageException extends RuntimeException {
    public DuplicateLanguageException(String message) {
        super(message);
    }
}