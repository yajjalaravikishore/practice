package com.pharmacy.exception;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;

import com.pharmacy.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // ─── 400 - Bad Request (Null / Empty Body) ────────────────────────────────
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleNullBody(HttpMessageNotReadableException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("400", "Request body must not be null or empty", null));
    }

//    // ─── 400 - Bad Request (@Valid Validation Failures) ──────────────────────
//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
//        String errors = ex.getBindingResult().getFieldErrors().stream()
//                .map(e -> e.getField() + ": " + e.getDefaultMessage())
//                .collect(Collectors.joining(", "));
//        return ResponseEntity
//                .status(HttpStatus.BAD_REQUEST)
//                .body(new ApiResponse<>("400", errors, null));
//    }
 // ─── 400 - Validation Errors ─────────────────────────────────────────────
    

    // ─── 400 - Bad Request (Wrong Path Variable Type e.g. /api/languages/abc) ─
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "Invalid value '" + ex.getValue() + "' for parameter '" + ex.getName() + "'";
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("400", message, null));
    }

    // ─── 400 - Bad Request (Missing Required @RequestParam) ───────────────────
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingParam(MissingServletRequestParameterException ex) {
        String message = "Required parameter '" + ex.getParameterName() + "' is missing";
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("400", message, null));
    }

    // ─── 404 - Not Found ──────────────────────────────────────────────────────
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse<>("404", ex.getMessage(), null));
    }

    // ─── 404 - No Handler Found (Wrong URL) ───────────────────────────────────
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoHandler(NoHandlerFoundException ex) {
        String message = "URL '" + ex.getRequestURL() + "' not found";
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ApiResponse<>("404", message, null));
    }

    // ─── 405 - Method Not Allowed (e.g. GET instead of POST) ─────────────────
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        String message = "Method '" + ex.getMethod() + "' is not allowed. Supported methods: "
                + ex.getSupportedHttpMethods();
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(new ApiResponse<>("405", message, null));
    }

    // ─── 409 - Conflict (Duplicate Language) ──────────────────────────────────
    @ExceptionHandler(DuplicateLanguageException.class)
    public ResponseEntity<ApiResponse<Void>> handleDuplicate(DuplicateLanguageException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ApiResponse<>("409", ex.getMessage(), null));
    }

    // ─── 409 - Conflict (Database Unique Constraint Violation) ───────────────
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrity(DataIntegrityViolationException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ApiResponse<>("409", "Data integrity violation: duplicate or invalid data", null));
    }

    // ─── 503 - Database Access Error ──────────────────────────────────────────
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiResponse<Void>> handleDatabaseError(DataAccessException ex) {
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ApiResponse<>("503", "Database error occurred. Please try again later", null));
    }

    // ─── 500 - Internal Server Error (Catch All) ──────────────────────────────
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneral(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiResponse<>("500", "An unexpected error occurred", null));
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationErrors(
            MethodArgumentNotValidException ex) {
 
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
 
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", 400);
        body.put("error", "Validation Failed");
        body.put("fieldErrors", fieldErrors);
 
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
 
    // ── Patient / Doctor / Appointment not found → 404 ─────────────────────
//    @ExceptionHandler(ResourceNotFoundException.class)
//    public ResponseEntity<Map<String, Object>> handleNotFound(
//            ResourceNotFoundException ex) {
//        return buildResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
//    }
 
    // ── Slot conflict (another patient booked same slot) → 409 ─────────────
    @ExceptionHandler(SlotAlreadyBookedException.class)
    public ResponseEntity<Map<String, Object>> handleSlotConflict(
            SlotAlreadyBookedException ex) {
        return buildResponse(HttpStatus.CONFLICT, "Slot Already Booked", ex.getMessage());
    }
 
    // ── Duplicate booking (same patient, same slot) → 409 ──────────────────
    @ExceptionHandler(DuplicateBookingException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(
            DuplicateBookingException ex) {
        return buildResponse(HttpStatus.CONFLICT, "Duplicate Booking", ex.getMessage());
    }
 
    // ── Business rule violation (outside shift, past date, etc.) → 400 ─────
    @ExceptionHandler(InvalidAppointmentException.class)
    public ResponseEntity<Map<String, Object>> handleInvalid(
            InvalidAppointmentException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, "Invalid Appointment", ex.getMessage());
    }
 
 // ─── 400 - Invalid Review (rating out of range, empty body, etc.) ──────────
    @ExceptionHandler(InvalidReviewException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidReview(InvalidReviewException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiResponse<>("400", ex.getMessage(), null));
    }
    // ── Helper ──────────────────────────────────────────────────────────────
    private ResponseEntity<Map<String, Object>> buildResponse(
            HttpStatus status, String error, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", error);
        body.put("message", message);
        return ResponseEntity.status(status).body(body);
    }
}