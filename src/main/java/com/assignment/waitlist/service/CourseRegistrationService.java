package com.assignment.waitlist.service;

import com.assignment.waitlist.domain.CourseOffering;
import com.assignment.waitlist.domain.EnrollmentActionOutcome;
import com.assignment.waitlist.domain.EnrollmentResult;
import com.assignment.waitlist.domain.Learner;
import com.assignment.waitlist.exception.DuplicateRequestException;
import com.assignment.waitlist.exception.InvalidRegistrationOperationException;
import com.assignment.waitlist.exception.OfferingNotFoundException;
import com.assignment.waitlist.exception.PrerequisiteNotMetException;
import com.assignment.waitlist.repository.CourseOfferingRepository;
import java.util.concurrent.locks.ReentrantLock;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CourseRegistrationService {

    private final CourseOfferingRepository repository;

    public EnrollmentResult enroll(String offeringId, String learnerId) {
        validateInputs(offeringId, learnerId);

        CourseOffering offering = repository.findOfferingById(offeringId)
                .orElseThrow(() -> new OfferingNotFoundException(offeringId));

        Learner learner = repository.findLearnerById(learnerId)
                .orElseThrow(() -> new InvalidRegistrationOperationException("Unknown learner: " + learnerId));

        ReentrantLock lock = offering.getLock();
        lock.lock();
        try {
            if (offering.isEnrolled(learnerId)) {
                throw new DuplicateRequestException(
                        "Learner '%s' is already enrolled in offering '%s'".formatted(learnerId, offeringId));
            }
            if (offering.isWaitlisted(learnerId)) {
                throw new DuplicateRequestException(
                        "Learner '%s' is already on the waitlist for offering '%s'".formatted(learnerId, offeringId));
            }

            if (!learner.hasCompleted(offering.getRequiredPrerequisiteCourseId())) {
                throw new PrerequisiteNotMetException(learnerId, offering.getRequiredPrerequisiteCourseId());
            }

            if (offering.hasAvailableSeat()) {
                offering.addEnrolled(learnerId);
                return EnrollmentResult.fromOffering(
                        EnrollmentActionOutcome.ENROLLED, offering, learnerId, null);
            }

            offering.enqueueWaitlist(learnerId);
            return EnrollmentResult.fromOffering(
                    EnrollmentActionOutcome.WAITLISTED, offering, learnerId, null);
        } finally {
            lock.unlock();
        }
    }

    public EnrollmentResult drop(String offeringId, String learnerId) {
        validateInputs(offeringId, learnerId);

        CourseOffering offering = repository.findOfferingById(offeringId)
                .orElseThrow(() -> new OfferingNotFoundException(offeringId));

        ReentrantLock lock = offering.getLock();
        lock.lock();
        try {
            if (offering.removeEnrolled(learnerId)) {
                String promotedLearnerId = promoteEarliestEligible(offering);
                EnrollmentActionOutcome outcome = (promotedLearnerId != null)
                        ? EnrollmentActionOutcome.DROPPED_WITH_PROMOTION
                        : EnrollmentActionOutcome.DROPPED_WITHOUT_PROMOTION;

                return EnrollmentResult.fromOffering(outcome, offering, learnerId, promotedLearnerId);
            }

            if (offering.removeWaitlisted(learnerId)) {
                return EnrollmentResult.fromOffering(
                        EnrollmentActionOutcome.REMOVED_FROM_WAITLIST, offering, learnerId, null);
            }

            throw new InvalidRegistrationOperationException(
                    "Learner '%s' is neither enrolled nor waitlisted in offering '%s'".formatted(learnerId, offeringId));
        } finally {
            lock.unlock();
        }
    }

    public EnrollmentResult getOfferingStatus(String offeringId) {
        if (offeringId == null || offeringId.isBlank()) {
            throw new InvalidRegistrationOperationException("offeringId must not be blank");
        }
        CourseOffering offering = repository.findOfferingById(offeringId)
                .orElseThrow(() -> new OfferingNotFoundException(offeringId));

        //Synchronizing the Operation
        ReentrantLock lock = offering.getLock();
        lock.lock();
        try {
            return EnrollmentResult.fromOffering(null, offering, null, null);
        } finally {
            lock.unlock();
        }
    }

    private String promoteEarliestEligible(CourseOffering offering) {
        while (offering.hasAvailableSeat()) {
            String candidateId = offering.pollNextWaitlisted();
            if (candidateId == null) {
                return null;
            }
            boolean eligible = repository.findLearnerById(candidateId)
                    .map(learner -> learner.hasCompleted(offering.getRequiredPrerequisiteCourseId()))
                    .orElse(false);

            if (eligible) {
                offering.addEnrolled(candidateId);
                return candidateId;
            }
        }
        return null;
    }

    private void validateInputs(String offeringId, String learnerId) {
        if (offeringId == null || offeringId.isBlank()) {
            throw new InvalidRegistrationOperationException("offeringId must not be blank");
        }
        if (learnerId == null || learnerId.isBlank()) {
            throw new InvalidRegistrationOperationException("learnerId must not be blank");
        }
    }
}
