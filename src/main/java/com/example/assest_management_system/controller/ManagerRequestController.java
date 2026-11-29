package com.example.assest_management_system.controller;

import com.example.assest_management_system.dto.AssetRequestResponse;
import com.example.assest_management_system.dto.DecisionRequest;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.enums.Decision;
import com.example.assest_management_system.enums.RequestStatus;
import com.example.assest_management_system.service.ManagerRequestService;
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
@RequestMapping("/manager/requests")
@RequiredArgsConstructor
@PreAuthorize("hasRole('MANAGER')")
public class ManagerRequestController {

    private final ManagerRequestService service;

    // Requests of the logged-in manager's team only
    @GetMapping
    public PageResponse<AssetRequestResponse> list(
            @RequestParam(required = false) RequestStatus status,
            @PageableDefault(size = 10, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listTeamRequests(status, pageable);
    }

    @GetMapping("/{id}")
    public AssetRequestResponse get(@PathVariable Long id) {
        return service.getTeamRequest(id);
    }

    @PostMapping("/{id}/approve")
    public AssetRequestResponse approve(@PathVariable Long id, @Valid @RequestBody DecisionRequest body) {
        return service.decide(id, Decision.APPROVED, body.comment());
    }

    @PostMapping("/{id}/reject")
    public AssetRequestResponse reject(@PathVariable Long id, @Valid @RequestBody DecisionRequest body) {
        return service.decide(id, Decision.REJECTED, body.comment());
    }
}

