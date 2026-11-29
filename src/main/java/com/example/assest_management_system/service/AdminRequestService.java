package com.example.assest_management_system.service;

import com.example.assest_management_system.dto.AssetRequestResponse;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.entity.AllocationHistory;
import com.example.assest_management_system.entity.Asset;
import com.example.assest_management_system.entity.AssetRequest;
import com.example.assest_management_system.enums.AssetStatus;
import com.example.assest_management_system.enums.RequestStatus;
import com.example.assest_management_system.exception.BadRequestException;
import com.example.assest_management_system.exception.ConflictException;
import com.example.assest_management_system.exception.ResourceNotFoundException;
import com.example.assest_management_system.repository.AllocationHistoryRepository;
import com.example.assest_management_system.repository.AssetRepository;
import com.example.assest_management_system.repository.AssetRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

// Admin side: allocate approved requests from stock, record returns
@Service
@RequiredArgsConstructor
public class AdminRequestService {

    private final AssetRequestRepository requestRepository;
    private final AssetRepository assetRepository;
    private final AllocationHistoryRepository historyRepository;
    private final RequestMapper mapper;

    // DEMO ONLY: lets ?simulateFailure=true break the allocation half-way to prove the rollback.
    // Set app.demo.rollback-enabled=false to switch the hook off completely.
    @Value("${app.demo.rollback-enabled:false}")
    private boolean demoRollbackEnabled;

    @Transactional(readOnly = true)
    public PageResponse<AssetRequestResponse> list(RequestStatus status, Long categoryId, Pageable pageable) {
        return PageResponse.from(mapper.toResponsePage(requestRepository.search(status, categoryId, pageable)));
    }

    @Transactional(readOnly = true)
    public AssetRequestResponse get(Long requestId) {
        AssetRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request " + requestId + " not found"));
        return mapper.toResponse(request);
    }

    /**
     * ONE transaction, three writes: request -> ALLOCATED, asset -> ALLOCATED, new history row.
     * Any exception (including the demo one) rolls all three back.
     */
    @Transactional
    public AssetRequestResponse allocate(Long requestId, Long assetId, boolean simulateFailure) {
        // Lock both rows so two admins cannot allocate the same request or the same asset together
        if (simulateFailure && !demoRollbackEnabled) {
            throw new BadRequestException("The rollback demo is disabled. Set app.demo.rollback-enabled=true");
        }
        AssetRequest request = requestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request " + requestId + " not found"));
        if (request.getStatus() != RequestStatus.APPROVED) {
            throw new ConflictException("Only an APPROVED request can be allocated (current status: "
                    + request.getStatus() + ")");
        }

        Asset asset = assetRepository.findByIdForUpdate(assetId)
                .orElseThrow(() -> new ResourceNotFoundException("Asset " + assetId + " not found"));
        if (asset.getStatus() != AssetStatus.AVAILABLE) {
            throw new ConflictException("Asset " + asset.getSerialNumber()
                    + " is not available (current status: " + asset.getStatus() + ")");
        }
        if (!asset.getCategory().getId().equals(request.getCategory().getId())) {
            throw new ConflictException("Asset " + asset.getSerialNumber() + " is a "
                    + asset.getCategory().getCategoryName() + " but the request is for a "
                    + request.getCategory().getCategoryName());
        }

        // Write 1 and 2. flush() sends the UPDATEs to MySQL now, so the rollback below is real
        request.setStatus(RequestStatus.ALLOCATED);
        asset.setStatus(AssetStatus.ALLOCATED);
        requestRepository.saveAndFlush(request);
        assetRepository.saveAndFlush(asset);

        if (demoRollbackEnabled && simulateFailure) {
            throw new IllegalStateException("Simulated failure before the history row is written");
        }

        // Write 3
        AllocationHistory history = new AllocationHistory();
        history.setAsset(asset);
        history.setRequest(request);
        history.setEmployee(request.getEmployee());
        history.setAllocatedAt(LocalDateTime.now());
        historyRepository.save(history);

        return mapper.toResponse(request);
    }

    /**
     * Admin records the physical return (employee may or may not have asked first).
     * ONE transaction: history.returnedAt, asset status, request -> RETURNED.
     */
    @Transactional
    public AssetRequestResponse recordReturn(Long requestId, AssetStatus assetStatusAfterReturn) {
        if (assetStatusAfterReturn != AssetStatus.AVAILABLE && assetStatusAfterReturn != AssetStatus.DAMAGED) {
            throw new BadRequestException("assetStatus must be AVAILABLE or DAMAGED");
        }

        AssetRequest request = requestRepository.findByIdForUpdate(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request " + requestId + " not found"));
        if (request.getStatus() != RequestStatus.ALLOCATED
                && request.getStatus() != RequestStatus.RETURN_REQUESTED) {
            throw new ConflictException("Only an ALLOCATED or RETURN_REQUESTED request can be returned (current status: "
                    + request.getStatus() + ")");
        }

        AllocationHistory history = historyRepository.findByRequest_IdAndReturnedAtIsNull(requestId)
                .orElseThrow(() -> new ConflictException("No open allocation found for request " + requestId));
        Asset asset = assetRepository.findByIdForUpdate(history.getAsset().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Asset for request " + requestId + " not found"));

        history.setReturnedAt(LocalDateTime.now());
        asset.setStatus(assetStatusAfterReturn);
        request.setStatus(RequestStatus.RETURNED);

        return mapper.toResponse(request);
    }
}
