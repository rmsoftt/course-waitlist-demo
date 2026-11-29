package com.example.waitlist.repository;

import com.example.waitlist.domain.CourseOffering;
import com.example.waitlist.domain.Learner;
import java.util.Optional;

public interface CourseOfferingRepository {
    Optional<CourseOffering> findOfferingById(String offeringId);
    void saveOffering(CourseOffering offering);
    Optional<Learner> findLearnerById(String learnerId);
    void saveLearner(Learner learner);
}
