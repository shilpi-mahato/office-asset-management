
package com.example.assest_management_system.controller;

import com.example.assest_management_system.dto.AssetRequestCreateRequest;
import com.example.assest_management_system.dto.AssetRequestResponse;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.service.AssetRequestService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/requests")
@RequiredArgsConstructor
@PreAuthorize("hasRole('EMPLOYEE')")
public class AssetRequestController {

    private final AssetRequestService assetRequestService;



    // EMPLOYEE: Request return of an allocated asset
    @PostMapping("/{id}/return")
    public AssetRequestResponse requestReturn(
            @PathVariable Long id) {

        return assetRequestService.requestReturn(id);
    }

    // Employee creates a new asset request
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssetRequestResponse createRequest(
            @Valid @RequestBody AssetRequestCreateRequest request) {

        return assetRequestService.create(request);
    }

    // Employee views all their own requests
    @GetMapping("/my")
    public PageResponse<AssetRequestResponse> getMyRequests(
            @PageableDefault(
                    size = 10,
                    sort = "requestedAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable) {

        return assetRequestService.getMyRequests(pageable);
    }

    // Employee views a specific request belonging to them
    @GetMapping("/{id}")
    public AssetRequestResponse getMyRequest(
            @PathVariable Long id) {

        return assetRequestService.getMyRequest(id);
    }
}
