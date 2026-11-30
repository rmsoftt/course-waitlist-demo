package com.assignment.waitlist.exception;

public class PrerequisiteNotMetException extends RuntimeException {
    public PrerequisiteNotMetException(String learnerId, String requiredCourseId) {
        super("Learner '%s' does not satisfy prerequisite '%s'".formatted(learnerId, requiredCourseId));
    }
}
