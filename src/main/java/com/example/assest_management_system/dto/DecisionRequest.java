package com.example.assest_management_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DecisionRequest(
        @NotBlank(message = "comment is required")
        @Size(max = 200, message = "comment must be at most 200 characters")
        String comment) {
}
