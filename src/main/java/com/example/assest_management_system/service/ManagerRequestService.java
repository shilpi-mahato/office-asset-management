package com.example.assest_management_system.service;


import com.example.assest_management_system.dto.AssetRequestResponse;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.entity.Approval;
import com.example.assest_management_system.entity.AssetRequest;
import com.example.assest_management_system.entity.User;
import com.example.assest_management_system.enums.Decision;
import com.example.assest_management_system.enums.RequestStatus;
import com.example.assest_management_system.exception.ConflictException;
import com.example.assest_management_system.exception.ResourceNotFoundException;
import com.example.assest_management_system.repository.ApprovalRepository;
import com.example.assest_management_system.repository.AssetRequestRepository;
import com.example.assest_management_system.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

// Manager side: sees and decides only requests raised by their own team
@Service
@RequiredArgsConstructor
public class ManagerRequestService {

    private final AssetRequestRepository requestRepository;
    private final ApprovalRepository approvalRepository;
    private final CurrentUserService currentUserService;
    private final RequestMapper mapper;

    @Transactional(readOnly = true)
    public PageResponse<AssetRequestResponse> listTeamRequests(RequestStatus status, Pageable pageable) {
        User manager = currentUserService.getCurrentUser();
        return PageResponse.from(mapper.toResponsePage(
                requestRepository.findForManager(manager.getId(), status, pageable)));
    }

    @Transactional(readOnly = true)
    public AssetRequestResponse getTeamRequest(Long requestId) {
        return mapper.toResponse(findTeamRequest(requestId));
    }

    @Transactional
    public AssetRequestResponse decide(Long requestId, Decision decision, String comment) {
        User manager = currentUserService.getCurrentUser();
        AssetRequest request = findTeamRequest(requestId);

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new ConflictException("Only a PENDING request can be decided (current status: "
                    + request.getStatus() + ")");
        }

        Approval approval = new Approval();
        approval.setRequest(request);
        approval.setManager(manager);
        approval.setDecision(decision);
        approval.setComment(comment.trim());
        approval.setDecisionDate(LocalDateTime.now());
        approvalRepository.save(approval);

        // approvals.request_id is UNIQUE, so even two simultaneous decisions cannot both be saved
        request.setStatus(decision == Decision.APPROVED ? RequestStatus.APPROVED : RequestStatus.REJECTED);
        return mapper.toResponse(request);
    }

    // 404 for a request outside the manager's team, so we do not reveal that it exists
    private AssetRequest findTeamRequest(Long requestId) {
        User manager = currentUserService.getCurrentUser();
        return requestRepository.findByIdAndEmployee_Manager_Id(requestId, manager.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Request " + requestId + " not found"));
    }
}

