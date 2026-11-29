package com.example.waitlist.config;

import com.example.waitlist.domain.CourseOffering;
import com.example.waitlist.domain.Learner;
import com.example.waitlist.repository.CourseOfferingRepository;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedDataConfig {

    @Bean
    CommandLineRunner seedDemoData(CourseOfferingRepository repository) {
        return args -> {
            repository.saveOffering(new CourseOffering("CS-201-FALL", "CS-201", "CS-101", 2));

            repository.saveLearner(new Learner("learner-1", Set.of("CS-101")));
            repository.saveLearner(new Learner("learner-2", Set.of("CS-101")));
            repository.saveLearner(new Learner("learner-3", Set.of("CS-101")));
            repository.saveLearner(new Learner("learner-4", Set.of("CS-101")));
            repository.saveLearner(new Learner("learner-ineligible", Set.of()));
        };
    }
}
