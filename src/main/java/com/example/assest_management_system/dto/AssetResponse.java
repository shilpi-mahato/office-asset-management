package com.example.assest_management_system.dto;

import com.example.assest_management_system.enums.AssetStatus;

public record AssetResponse(
        Long id,
        String serialNumber,
        AssetStatus status,
        Long categoryId,
        String categoryName) {
}
