package com.example.waitlist.exception;

public class InvalidRegistrationOperationException extends RuntimeException {
    public InvalidRegistrationOperationException(String message) {
        super(message);
    }
}
