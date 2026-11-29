package com.example.assest_management_system.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AllocateRequest(
        @NotNull(message = "assetId is required")
        @Positive(message = "assetId must be a positive number")
        Long assetId) {
}
