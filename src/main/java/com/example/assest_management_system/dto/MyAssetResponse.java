package com.example.assest_management_system.dto;

import java.time.LocalDateTime;

// An asset currently held by the logged-in employee
public record MyAssetResponse(
        Long assetId,
        String serialNumber,
        Long categoryId,
        String categoryName,
        Long requestId,
        LocalDateTime allocatedAt) {
}
