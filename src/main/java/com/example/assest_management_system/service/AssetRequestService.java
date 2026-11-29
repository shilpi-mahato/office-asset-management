
package com.example.assest_management_system.service;

import com.example.assest_management_system.dto.AssetRequestCreateRequest;
import com.example.assest_management_system.dto.AssetRequestResponse;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.entity.AssetCategory;
import com.example.assest_management_system.entity.AssetRequest;
import com.example.assest_management_system.entity.User;
import com.example.assest_management_system.enums.RequestStatus;
import com.example.assest_management_system.exception.ConflictException;
import com.example.assest_management_system.exception.ResourceNotFoundException;
import com.example.assest_management_system.repository.AssetCategoryRepository;
import com.example.assest_management_system.repository.AssetRequestRepository;
import com.example.assest_management_system.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Employee side of the request lifecycle
@Service
@RequiredArgsConstructor
public class AssetRequestService {

    // A request is "open" until it is rejected or fully returned
    private static final List<RequestStatus> OPEN_STATUSES = List.of(
            RequestStatus.PENDING,
            RequestStatus.APPROVED,
            RequestStatus.ALLOCATED,
            RequestStatus.RETURN_REQUESTED);

    private final AssetRequestRepository requestRepository;
    private final AssetCategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;
    private final RequestMapper mapper;

    @Transactional
    public AssetRequestResponse create(AssetRequestCreateRequest request) {
        User employee = currentUserService.getCurrentUser();

        // Without a manager nobody could ever approve the request
        if (employee.getManager() == null) {
            throw new ConflictException("You have no manager assigned, so your request cannot be approved. Contact the admin");
        }

        AssetCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category " + request.categoryId() + " not found"));

        // Business rule: one open request per category per employee
        if (requestRepository.existsByEmployee_IdAndCategory_IdAndStatusIn(
                employee.getId(), category.getId(), OPEN_STATUSES)) {
            throw new ConflictException("You already have an open request for this category");
        }

        AssetRequest assetRequest = new AssetRequest();
        assetRequest.setEmployee(employee);
        assetRequest.setCategory(category);
        assetRequest.setReason(request.reason().trim());
        assetRequest.setStatus(RequestStatus.PENDING);
        assetRequest.setRequestedAt(LocalDateTime.now());

        return mapper.toResponse(requestRepository.save(assetRequest));
    }

    @Transactional(readOnly = true)
    public PageResponse<AssetRequestResponse> getMyRequests(Pageable pageable) {
        User employee = currentUserService.getCurrentUser();
        return PageResponse.from(mapper.toResponsePage(
                requestRepository.findByEmployee_Id(employee.getId(), pageable)));
    }

    @Transactional(readOnly = true)
    public AssetRequestResponse getMyRequest(Long requestId) {
        return mapper.toResponse(findMine(requestId));
    }

    // Employee asks to give the asset back. The admin then records the actual return.
    @Transactional
    public AssetRequestResponse requestReturn(Long requestId) {
        AssetRequest request = findMine(requestId);
        if (request.getStatus() != RequestStatus.ALLOCATED) {
            throw new ConflictException("Only an ALLOCATED request can be returned (current status: "
                    + request.getStatus() + ")");
        }
        request.setStatus(RequestStatus.RETURN_REQUESTED);
        return mapper.toResponse(request);
    }

    // 404 (not 403) for someone else's request, so we do not reveal that it exists
    private AssetRequest findMine(Long requestId) {
        User employee = currentUserService.getCurrentUser();
        return requestRepository.findByIdAndEmployee_Id(requestId, employee.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Request " + requestId + " not found"));
    }
}
