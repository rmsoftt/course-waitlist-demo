package com.assignment.waitlist.domain;

import java.util.Set;

public record Learner(String learnerId, Set<String> completedCourseIds) {
    public Learner {
        if (learnerId == null || learnerId.isBlank()) {
            throw new IllegalArgumentException("learnerId must not be blank");
        }
        completedCourseIds = completedCourseIds == null ? Set.of() : Set.copyOf(completedCourseIds);
    }

    public boolean hasCompleted(String courseId) {
        return courseId == null || courseId.isBlank() || completedCourseIds.contains(courseId);
    }
}
