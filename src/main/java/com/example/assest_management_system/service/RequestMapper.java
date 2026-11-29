package com.example.assest_management_system.service;

import com.example.assest_management_system.dto.AssetRequestResponse;
import com.example.assest_management_system.entity.AllocationHistory;
import com.example.assest_management_system.entity.Approval;
import com.example.assest_management_system.entity.AssetRequest;
import com.example.assest_management_system.repository.AllocationHistoryRepository;
import com.example.assest_management_system.repository.ApprovalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Builds AssetRequestResponse (request + manager decision + allocation).
// Must be called inside a service @Transactional method (it reads lazy fields).
@Component
@RequiredArgsConstructor
public class RequestMapper {

    private final ApprovalRepository approvalRepository;
    private final AllocationHistoryRepository historyRepository;

    public AssetRequestResponse toResponse(AssetRequest request) {
        Approval approval = approvalRepository.findByRequest_Id(request.getId()).orElse(null);
        AllocationHistory history = historyRepository.findByRequest_Id(request.getId()).orElse(null);
        return build(request, approval, history);
    }

    // A whole page costs 2 extra queries in total, not 2 per row
    public Page<AssetRequestResponse> toResponsePage(Page<AssetRequest> page) {
        List<Long> ids = page.getContent().stream().map(AssetRequest::getId).toList();
        Map<Long, Approval> approvals = new HashMap<>();
        Map<Long, AllocationHistory> histories = new HashMap<>();
        if (!ids.isEmpty()) {
            approvalRepository.findByRequest_IdIn(ids)
                    .forEach(a -> approvals.put(a.getRequest().getId(), a));
            historyRepository.findByRequest_IdIn(ids)
                    .forEach(h -> histories.put(h.getRequest().getId(), h));
        }
        return page.map(r -> build(r, approvals.get(r.getId()), histories.get(r.getId())));
    }

    private AssetRequestResponse build(AssetRequest r, Approval a, AllocationHistory h) {
        return new AssetRequestResponse(
                r.getId(),
                r.getEmployee().getId(),
                r.getEmployee().getUsername(),
                r.getCategory().getId(),
                r.getCategory().getCategoryName(),
                r.getReason(),
                r.getStatus(),
                r.getRequestedAt(),
                a == null ? null : a.getDecision(),
                a == null ? null : a.getComment(),
                a == null ? null : a.getDecisionDate(),
                h == null ? null : h.getAsset().getId(),
                h == null ? null : h.getAsset().getSerialNumber(),
                h == null ? null : h.getAllocatedAt(),
                h == null ? null : h.getReturnedAt());
    }
}
