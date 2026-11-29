package com.example.assest_management_system.dto;

import com.example.assest_management_system.enums.AssetStatus;

// Used as the JPQL constructor-expression target, and as a row of the report
public record StatusCountResponse(AssetStatus status, Long count) {
}
