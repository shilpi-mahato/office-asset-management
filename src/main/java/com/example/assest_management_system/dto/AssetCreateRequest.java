package com.example.assest_management_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AssetCreateRequest(

        @NotBlank(message = "serialNumber must not be blank")
        @Size(max = 50, message = "serialNumber must be at most 50 characters")
        @Pattern(regexp = "^\\s*[A-Za-z0-9_-]+\\s*$",
                message = "serialNumber may only contain letters, digits, hyphen and underscore")
        String serialNumber,

        @NotNull(message = "categoryId is required")
        @Positive(message = "categoryId must be a positive number")
        Long categoryId) {
}
