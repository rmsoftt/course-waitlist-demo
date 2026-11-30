package com.assignment.waitlist.repository;

import com.assignment.waitlist.domain.CourseOffering;
import com.assignment.waitlist.domain.Learner;
import java.util.Optional;

public interface CourseOfferingRepository {
    Optional<CourseOffering> findOfferingById(String offeringId);
    void saveOffering(CourseOffering offering);
    Optional<Learner> findLearnerById(String learnerId);
    void saveLearner(Learner learner);
}
