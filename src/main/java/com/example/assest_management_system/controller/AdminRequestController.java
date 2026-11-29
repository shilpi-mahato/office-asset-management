package com.example.assest_management_system.controller;


import com.example.assest_management_system.dto.AllocateRequest;
import com.example.assest_management_system.dto.AssetRequestResponse;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.dto.ReturnAssetRequest;
import com.example.assest_management_system.enums.RequestStatus;
import com.example.assest_management_system.service.AdminRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/requests")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminRequestController {

    private final AdminRequestService service;

    // e.g. GET /admin/requests?status=APPROVED  -> the allocation queue
    @GetMapping
    public PageResponse<AssetRequestResponse> list(
            @RequestParam(required = false) RequestStatus status,
            @RequestParam(required = false) Long categoryId,
            @PageableDefault(size = 10, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.list(status, categoryId, pageable);
    }

    @GetMapping("/{id}")
    public AssetRequestResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    // simulateFailure is the rollback demo hook (only works when app.demo.rollback-enabled=true)
    @PostMapping("/{id}/allocate")
    public AssetRequestResponse allocate(
            @PathVariable Long id,
            @Valid @RequestBody AllocateRequest body,
            @RequestParam(defaultValue = "false") boolean simulateFailure) {
        return service.allocate(id, body.assetId(), simulateFailure);
    }

    @PostMapping("/{id}/return")
    public AssetRequestResponse recordReturn(@PathVariable Long id, @Valid @RequestBody ReturnAssetRequest body) {
        return service.recordReturn(id, body.assetStatus());
    }
}

