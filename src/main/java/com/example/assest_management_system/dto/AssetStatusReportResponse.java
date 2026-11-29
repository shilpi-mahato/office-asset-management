package com.example.assest_management_system.dto;

import java.util.List;

public record AssetStatusReportResponse(long total, List<StatusCountResponse> byStatus) {
}
