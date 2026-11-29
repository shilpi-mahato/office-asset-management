package com.example.assest_management_system.dto;

import com.example.assest_management_system.enums.AssetStatus;
import jakarta.validation.constraints.NotNull;

public record AssetStatusRequest(
        @NotNull(message = "status is required")
        AssetStatus status) {
}
