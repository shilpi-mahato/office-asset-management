
package com.example.assest_management_system.dto;

import com.example.assest_management_system.enums.RequestStatus;

import java.time.LocalDateTime;

public record AssetRequestResponse(

        Long requestId,

        Long categoryId,

        String categoryName,

        String reason,

        RequestStatus status,

        LocalDateTime requestedAt

) {
}
