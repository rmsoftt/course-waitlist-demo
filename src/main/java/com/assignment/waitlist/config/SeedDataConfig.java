package com.assignment.waitlist.config;

import com.assignment.waitlist.domain.CourseOffering;
import com.assignment.waitlist.domain.Learner;
import com.assignment.waitlist.repository.CourseOfferingRepository;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Component
public class SeedDataConfig {

    @Bean
    CommandLineRunner seedDemoData(CourseOfferingRepository repository) {
        return args -> {
            repository.saveOffering(new CourseOffering("CS-201-GENAI", "CS-201", "CS-101", 2));

            repository.saveLearner(new Learner("learner-1", Set.of("CS-101")));
            repository.saveLearner(new Learner("learner-2", Set.of("CS-101")));
            repository.saveLearner(new Learner("learner-3", Set.of("CS-101")));
            repository.saveLearner(new Learner("learner-4", Set.of("CS-101")));
            repository.saveLearner(new Learner("learner-ineligible", Set.of()));
        };
    }
}
