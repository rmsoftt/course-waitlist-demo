package com.assignment.waitlist.dto;

import jakarta.validation.constraints.NotBlank;

public record EnrollmentRequest(@NotBlank(message = "learnerId is required") String learnerId) {}
