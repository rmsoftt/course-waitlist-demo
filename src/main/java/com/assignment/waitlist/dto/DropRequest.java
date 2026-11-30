package com.assignment.waitlist.dto;

import jakarta.validation.constraints.NotBlank;

public record DropRequest(@NotBlank(message = "learnerId is required") String learnerId) {}
