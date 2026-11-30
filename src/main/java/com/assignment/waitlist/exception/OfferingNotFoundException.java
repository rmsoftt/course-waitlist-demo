package com.assignment.waitlist.exception;

public class OfferingNotFoundException extends RuntimeException {
    public OfferingNotFoundException(String offeringId) {
        super("Course offering not found: " + offeringId);
    }
}
