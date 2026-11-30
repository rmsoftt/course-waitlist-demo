package com.assignment.waitlist.domain;

import java.util.List;
import java.util.Set;

public record EnrollmentResult(
        EnrollmentActionOutcome outcome,
        String offeringId,
        String subjectLearnerId,
        String promotedLearnerId,
        int capacity,
        int enrolledCount,
        int waitlistCount,
        Set<String> enrolledLearners,
        List<String> waitlistQueue
) {
    public static EnrollmentResult fromOffering(
            EnrollmentActionOutcome outcome,
            CourseOffering offering,
            String subjectLearnerId,
            String promotedLearnerId) {
        Set<String> enrolled = offering.getEnrolledSnapshot();
        List<String> waitlist = offering.getWaitlistSnapshot();
        return new EnrollmentResult(
                outcome,
                offering.getOfferingId(),
                subjectLearnerId,
                promotedLearnerId,
                offering.getCapacity(),
                offering.getEnrolledCount(),
                offering.getWaitlistCount(),
                enrolled,
                waitlist
        );
    }
}
