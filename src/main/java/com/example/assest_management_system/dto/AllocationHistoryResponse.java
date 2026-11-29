package com.example.assest_management_system.dto;
import java.time.LocalDateTime;

public record AllocationHistoryResponse(
        Long allocationId,
        Long assetId,
        String serialNumber,
        Long requestId,
        Long employeeId,
        String employeeUsername,
        LocalDateTime allocatedAt,
        LocalDateTime returnedAt) {
}

