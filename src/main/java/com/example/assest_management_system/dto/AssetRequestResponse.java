
package com.example.assest_management_system.dto;

import com.example.assest_management_system.enums.Decision;
import com.example.assest_management_system.enums.RequestStatus;

import java.time.LocalDateTime;
public record AssetRequestResponse(
        Long requestId,
        Long employeeId,
        String employeeUsername,
        Long categoryId,
        String categoryName,
        String reason,
        RequestStatus status,
        LocalDateTime requestedAt,
        Decision managerDecision,
        String managerComment,
        LocalDateTime decidedAt,
        Long assetId,
        String assetSerialNumber,
        LocalDateTime allocatedAt,
        LocalDateTime returnedAt) {
}