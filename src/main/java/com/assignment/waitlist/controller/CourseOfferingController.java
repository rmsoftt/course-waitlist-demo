package com.assignment.waitlist.controller;

import com.assignment.waitlist.domain.EnrollmentResult;
import com.assignment.waitlist.dto.DropRequest;
import com.assignment.waitlist.dto.EnrollmentRequest;
import com.assignment.waitlist.service.CourseRegistrationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/offerings/{offeringId}")
@RequiredArgsConstructor
public class CourseOfferingController {

    private final CourseRegistrationService registrationService;

    @GetMapping
    public ResponseEntity<EnrollmentResult> getOffering(@PathVariable String offeringId) {
        return ResponseEntity.ok(registrationService.getOfferingStatus(offeringId));
    }

    @PostMapping("/enroll")
    public ResponseEntity<EnrollmentResult> enroll(
            @PathVariable String offeringId,
            @Valid @RequestBody EnrollmentRequest request) {
        return ResponseEntity.ok(registrationService.enroll(offeringId, request.learnerId()));
    }

    @PostMapping("/drop")
    public ResponseEntity<EnrollmentResult> drop(
            @PathVariable String offeringId,
            @Valid @RequestBody DropRequest request) {
        return ResponseEntity.ok(registrationService.drop(offeringId, request.learnerId()));
    }
}
