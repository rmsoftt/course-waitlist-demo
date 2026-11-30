package com.assignment.waitlist.domain;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import lombok.Getter;

public class CourseOffering {
    @Getter
    private final String offeringId;
    @Getter
    private final String courseCode;
    @Getter
    private final String requiredPrerequisiteCourseId;
    @Getter
    private final int capacity;

    private final Set<String> enrolledLearnerIds = new LinkedHashSet<>();
    private final Deque<String> waitlist = new ArrayDeque<>();
    @Getter
    private final ReentrantLock lock = new ReentrantLock(true);

    public CourseOffering(String offeringId, String courseCode, String requiredPrerequisiteCourseId, int capacity) {
        if (offeringId == null || offeringId.isBlank()) {
            throw new IllegalArgumentException("offeringId must not be blank");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be greater than zero");
        }
        this.offeringId = offeringId;
        this.courseCode = courseCode;
        this.requiredPrerequisiteCourseId = requiredPrerequisiteCourseId;
        this.capacity = capacity;
    }

    public boolean isEnrolled(String learnerId) {
        return enrolledLearnerIds.contains(learnerId);
    }

    public boolean isWaitlisted(String learnerId) {
        return waitlist.contains(learnerId);
    }

    public boolean hasAvailableSeat() {
        return enrolledLearnerIds.size() < capacity;
    }

    public int getEnrolledCount() {
        return enrolledLearnerIds.size();
    }

    public int getWaitlistCount() {
        return waitlist.size();
    }

    public void addEnrolled(String learnerId) {
        if (!hasAvailableSeat()) {
            throw new IllegalStateException("Cannot enroll learner when offering is at capacity");
        }
        waitlist.remove(learnerId);
        enrolledLearnerIds.add(learnerId);
    }

    public boolean removeEnrolled(String learnerId) {
        return enrolledLearnerIds.remove(learnerId);
    }

    public void enqueueWaitlist(String learnerId) {
        if (!enrolledLearnerIds.contains(learnerId) && !waitlist.contains(learnerId)) {
            waitlist.addLast(learnerId);
        }
    }

    public String pollNextWaitlisted() {
        return waitlist.pollFirst();
    }

    public boolean removeWaitlisted(String learnerId) {
        return waitlist.remove(learnerId);
    }

    public Set<String> getEnrolledSnapshot() {
        return Collections.unmodifiableSet(new LinkedHashSet<>(enrolledLearnerIds));
    }

    public List<String> getWaitlistSnapshot() {
        return List.copyOf(waitlist);
    }
}
