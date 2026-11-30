package com.assignment.waitlist.controller;

import com.assignment.waitlist.exception.DuplicateRequestException;
import com.assignment.waitlist.exception.InvalidRegistrationOperationException;
import com.assignment.waitlist.exception.OfferingNotFoundException;
import com.assignment.waitlist.exception.PrerequisiteNotMetException;
import java.time.Instant;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(OfferingNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(OfferingNotFoundException ex) {
        return build(HttpStatus.NOT_FOUND, "OFFERING_NOT_FOUND", ex.getMessage());
    }

    @ExceptionHandler(PrerequisiteNotMetException.class)
    public ResponseEntity<Map<String, Object>> handlePrerequisite(PrerequisiteNotMetException ex) {
        return build(HttpStatus.UNPROCESSABLE_CONTENT, "PREREQUISITE_NOT_MET", ex.getMessage());
    }

    @ExceptionHandler(DuplicateRequestException.class)
    public ResponseEntity<Map<String, Object>> handleDuplicate(DuplicateRequestException ex) {
        return build(HttpStatus.CONFLICT, "DUPLICATE_REQUEST", ex.getMessage());
    }

    @ExceptionHandler(InvalidRegistrationOperationException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidOperation(InvalidRegistrationOperationException ex) {
        return build(HttpStatus.BAD_REQUEST, "INVALID_OPERATION", ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");
        return build(HttpStatus.BAD_REQUEST, "INVALID_OPERATION", detail);
    }

    private ResponseEntity<Map<String, Object>> build(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(Map.of(
                "timestamp", Instant.now().toString(),
                "errorCode", code,
                "message", message != null ? message : ""
        ));
    }
}
