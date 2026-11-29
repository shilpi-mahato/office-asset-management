
package com.example.assest_management_system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AssetRequestCreateRequest(

        @NotNull(message = "Category ID is required")
        @Positive(message = "Category ID must be positive")
        Long categoryId,

        @NotBlank(message = "Reason is required")
        @Size(max = 200, message = "Reason must not exceed 200 characters")
        String reason

) {
}
