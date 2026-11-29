package com.example.assest_management_system.controller;

import com.example.assest_management_system.dto.AssetStatusReportResponse;
import com.example.assest_management_system.service.AssetService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class ReportController {

    private final AssetService assetService;

    // Assets per status, optionally for one category. (Allocation history: GET /assets/{id}/history)
    @GetMapping("/assets-by-status")
    public AssetStatusReportResponse assetsByStatus(@RequestParam(required = false) Long categoryId) {
        return assetService.statusReport(categoryId);
    }
}
