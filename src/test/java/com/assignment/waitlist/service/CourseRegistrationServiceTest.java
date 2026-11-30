package com.assignment.waitlist.service;

import static org.junit.jupiter.api.Assertions.*;

import com.assignment.waitlist.domain.CourseOffering;
import com.assignment.waitlist.domain.EnrollmentActionOutcome;
import com.assignment.waitlist.domain.EnrollmentResult;
import com.assignment.waitlist.domain.Learner;
import com.assignment.waitlist.exception.DuplicateRequestException;
import com.assignment.waitlist.exception.InvalidRegistrationOperationException;
import com.assignment.waitlist.exception.OfferingNotFoundException;
import com.assignment.waitlist.exception.PrerequisiteNotMetException;
import com.assignment.waitlist.repository.InMemoryCourseOfferingRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CourseRegistrationServiceTest {

    private static final String OFFERING_ID = "CS-201-FALL";
    private InMemoryCourseOfferingRepository repository;
    private CourseRegistrationService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryCourseOfferingRepository();
        service = new CourseRegistrationService(repository);

        repository.saveOffering(new CourseOffering(OFFERING_ID, "CS-201", "CS-101", 2));
        repository.saveLearner(new Learner("L1", Set.of("CS-101")));
        repository.saveLearner(new Learner("L2", Set.of("CS-101")));
        repository.saveLearner(new Learner("L3", Set.of("CS-101")));
        repository.saveLearner(new Learner("L4", Set.of("CS-101")));
        repository.saveLearner(new Learner("L_NO_PREREQ", Set.of()));
    }

    @Test
    void enrollSucceedsWhenCapacityRemainsAndPrerequisiteMet() {
        EnrollmentResult result = service.enroll(OFFERING_ID, "L1");

        assertEquals(EnrollmentActionOutcome.ENROLLED, result.outcome());
        assertEquals(1, result.enrolledCount());
        assertEquals(0, result.waitlistCount());
        assertTrue(result.enrolledLearners().contains("L1"));
    }

    @Test
    void enrollPlacesEligibleLearnerOnWaitlistWhenFull() {
        service.enroll(OFFERING_ID, "L1");
        service.enroll(OFFERING_ID, "L2");

        EnrollmentResult waitlistResult = service.enroll(OFFERING_ID, "L3");

        assertEquals(EnrollmentActionOutcome.WAITLISTED, waitlistResult.outcome());
        assertEquals(2, waitlistResult.enrolledCount());
        assertEquals(1, waitlistResult.waitlistCount());
        assertEquals(List.of("L3"), waitlistResult.waitlistQueue());
    }

    @Test
    void duplicateEnrollmentOrWaitlistRequestsAreRejectedWithoutStateCorruption() {
        service.enroll(OFFERING_ID, "L1");
        service.enroll(OFFERING_ID, "L2");
        service.enroll(OFFERING_ID, "L3");

        assertThrows(DuplicateRequestException.class, () -> service.enroll(OFFERING_ID, "L1"));
        assertThrows(DuplicateRequestException.class, () -> service.enroll(OFFERING_ID, "L3"));

        EnrollmentResult status = service.getOfferingStatus(OFFERING_ID);
        assertEquals(Set.of("L1", "L2"), status.enrolledLearners());
        assertEquals(List.of("L3"), status.waitlistQueue());
    }

    @Test
    void prerequisiteFailurePreventsEnrollmentAndWaitlisting() {
        assertThrows(PrerequisiteNotMetException.class, () -> service.enroll(OFFERING_ID, "L_NO_PREREQ"));

        service.enroll(OFFERING_ID, "L1");
        service.enroll(OFFERING_ID, "L2");
        assertThrows(PrerequisiteNotMetException.class, () -> service.enroll(OFFERING_ID, "L_NO_PREREQ"));

        EnrollmentResult status = service.getOfferingStatus(OFFERING_ID);
        assertEquals(2, status.enrolledCount());
        assertEquals(0, status.waitlistCount());
    }

    @Test
    void dropPromotesEarliestEligibleLearnerInFifoOrder() {
        service.enroll(OFFERING_ID, "L1");
        service.enroll(OFFERING_ID, "L2");
        service.enroll(OFFERING_ID, "L3");
        service.enroll(OFFERING_ID, "L4");

        EnrollmentResult dropResult = service.drop(OFFERING_ID, "L1");

        assertEquals(EnrollmentActionOutcome.DROPPED_WITH_PROMOTION, dropResult.outcome());
        assertEquals("L3", dropResult.promotedLearnerId());
        assertEquals(Set.of("L2", "L3"), dropResult.enrolledLearners());
        assertEquals(List.of("L4"), dropResult.waitlistQueue());
    }

    @Test
    void dropSkipsAndEvictsWaitlistedLearnerIfPrerequisiteWasRevokedBeforePromotion() {
        service.enroll(OFFERING_ID, "L1");
        service.enroll(OFFERING_ID, "L2");
        service.enroll(OFFERING_ID, "L3");
        service.enroll(OFFERING_ID, "L4");

        repository.saveLearner(new Learner("L3", Set.of()));

        EnrollmentResult dropResult = service.drop(OFFERING_ID, "L1");

        assertEquals(EnrollmentActionOutcome.DROPPED_WITH_PROMOTION, dropResult.outcome());
        assertEquals("L4", dropResult.promotedLearnerId());
        assertEquals(Set.of("L2", "L4"), dropResult.enrolledLearners());
        assertTrue(dropResult.waitlistQueue().isEmpty());
    }

    @Test
    void invalidAndRepeatedDropsFailCleanlyWithoutCorruptingState() {
        service.enroll(OFFERING_ID, "L1");
        service.enroll(OFFERING_ID, "L2");
        service.enroll(OFFERING_ID, "L3");

        service.drop(OFFERING_ID, "L1");

        assertThrows(InvalidRegistrationOperationException.class, () -> service.drop(OFFERING_ID, "L1"));
        assertThrows(InvalidRegistrationOperationException.class, () -> service.drop(OFFERING_ID, "L4"));
        assertThrows(OfferingNotFoundException.class, () -> service.drop("UNKNOWN", "L2"));

        EnrollmentResult status = service.getOfferingStatus(OFFERING_ID);
        assertEquals(Set.of("L2", "L3"), status.enrolledLearners());
        assertTrue(status.waitlistQueue().isEmpty());
    }

    @Test
    void dropWaitlistedLearnerRemovesFromWaitlistCleanly() {
        service.enroll(OFFERING_ID, "L1");
        service.enroll(OFFERING_ID, "L2");
        service.enroll(OFFERING_ID, "L3");
        service.enroll(OFFERING_ID, "L4");

        EnrollmentResult dropResult = service.drop(OFFERING_ID, "L3");

        assertEquals(EnrollmentActionOutcome.REMOVED_FROM_WAITLIST, dropResult.outcome());
        assertNull(dropResult.promotedLearnerId());
        assertEquals(2, dropResult.enrolledCount());
        assertEquals(Set.of("L1", "L2"), dropResult.enrolledLearners());
        assertEquals(1, dropResult.waitlistCount());
        assertEquals(List.of("L4"), dropResult.waitlistQueue());
    }

    @Test
    void dropSkipsAndEvictsMultipleIneligibleWaitlistedLearnersUntilEligibleFound() {
        repository.saveLearner(new Learner("L5", Set.of("CS-101")));
        service.enroll(OFFERING_ID, "L1");
        service.enroll(OFFERING_ID, "L2");
        service.enroll(OFFERING_ID, "L3");
        service.enroll(OFFERING_ID, "L4");
        service.enroll(OFFERING_ID, "L5");

        // Revoke prerequisites for both L3 and L4 while in waitlist
        repository.saveLearner(new Learner("L3", Set.of()));
        repository.saveLearner(new Learner("L4", Set.of()));

        EnrollmentResult dropResult = service.drop(OFFERING_ID, "L1");

        assertEquals(EnrollmentActionOutcome.DROPPED_WITH_PROMOTION, dropResult.outcome());
        assertEquals("L5", dropResult.promotedLearnerId());
        assertEquals(Set.of("L2", "L5"), dropResult.enrolledLearners());
        assertTrue(dropResult.waitlistQueue().isEmpty());
    }

    @Test
    void concurrentEnrollmentsRespectCapacityAndWaitlistUniqueness() throws Exception {
        int totalThreads = 20;
        for (int i = 1; i <= totalThreads; i++) {
            repository.saveLearner(new Learner("CONC-" + i, Set.of("CS-101")));
        }

        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<EnrollmentResult>> futures = new ArrayList<>();

        for (int i = 1; i <= totalThreads; i++) {
            final String learnerId = "CONC-" + i;
            futures.add(executor.submit(() -> {
                startLatch.await();
                return service.enroll(OFFERING_ID, learnerId);
            }));
        }

        startLatch.countDown();
        for (Future<EnrollmentResult> future : futures) {
            future.get(5, TimeUnit.SECONDS);
        }
        executor.shutdown();

        EnrollmentResult finalState = service.getOfferingStatus(OFFERING_ID);
        assertEquals(2, finalState.enrolledCount());
        assertEquals(18, finalState.waitlistCount());
        for (String enrolled : finalState.enrolledLearners()) {
            assertFalse(finalState.waitlistQueue().contains(enrolled));
        }
    }

    @Test
    void concurrentDropsAtomicallyPromoteWaitlistedLearnersWithoutOverEnrollment() throws Exception {
        repository.saveLearner(new Learner("L5", Set.of("CS-101")));
        repository.saveLearner(new Learner("L6", Set.of("CS-101")));

        service.enroll(OFFERING_ID, "L1");
        service.enroll(OFFERING_ID, "L2");
        service.enroll(OFFERING_ID, "L3");
        service.enroll(OFFERING_ID, "L4");
        service.enroll(OFFERING_ID, "L5");
        service.enroll(OFFERING_ID, "L6");

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);

        Future<EnrollmentResult> drop1 = executor.submit(() -> {
            startLatch.await();
            return service.drop(OFFERING_ID, "L1");
        });
        Future<EnrollmentResult> drop2 = executor.submit(() -> {
            startLatch.await();
            return service.drop(OFFERING_ID, "L2");
        });

        startLatch.countDown();
        EnrollmentResult res1 = drop1.get(5, TimeUnit.SECONDS);
        EnrollmentResult res2 = drop2.get(5, TimeUnit.SECONDS);
        executor.shutdown();

        assertEquals(EnrollmentActionOutcome.DROPPED_WITH_PROMOTION, res1.outcome());
        assertEquals(EnrollmentActionOutcome.DROPPED_WITH_PROMOTION, res2.outcome());

        EnrollmentResult finalState = service.getOfferingStatus(OFFERING_ID);
        assertEquals(2, finalState.enrolledCount());
        assertEquals(2, finalState.waitlistCount());
        assertEquals(Set.of("L3", "L4"), finalState.enrolledLearners());
        assertEquals(List.of("L5", "L6"), finalState.waitlistQueue());
    }
}
