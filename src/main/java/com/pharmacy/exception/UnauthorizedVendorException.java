package com.pharmacy.exception;
public class UnauthorizedVendorException extends RuntimeException {
    public UnauthorizedVendorException(String message) {
        super(message);
    }
}
 