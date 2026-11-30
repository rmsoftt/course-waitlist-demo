package com.assignment.waitlist.repository;

import com.assignment.waitlist.domain.CourseOffering;
import com.assignment.waitlist.domain.Learner;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryCourseOfferingRepository implements CourseOfferingRepository {
    private final Map<String, CourseOffering> offerings = new ConcurrentHashMap<>();
    private final Map<String, Learner> learners = new ConcurrentHashMap<>();

    @Override
    public Optional<CourseOffering> findOfferingById(String offeringId) {
        return Optional.ofNullable(offerings.get(offeringId));
    }

    @Override
    public void saveOffering(CourseOffering offering) {
        offerings.put(offering.getOfferingId(), offering);
    }

    @Override
    public Optional<Learner> findLearnerById(String learnerId) {
        return Optional.ofNullable(learners.get(learnerId));
    }

    @Override
    public void saveLearner(Learner learner) {
        learners.put(learner.learnerId(), learner);
    }
}
