package com.example.assest_management_system.service;

import com.example.assest_management_system.dto.AllocationHistoryResponse;
import com.example.assest_management_system.dto.AssetCreateRequest;
import com.example.assest_management_system.dto.AssetResponse;
import com.example.assest_management_system.dto.AssetStatusReportResponse;
import com.example.assest_management_system.dto.MyAssetResponse;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.dto.StatusCountResponse;
import com.example.assest_management_system.entity.Asset;
import com.example.assest_management_system.entity.AssetCategory;
import com.example.assest_management_system.entity.User;
import com.example.assest_management_system.enums.AssetStatus;
import com.example.assest_management_system.exception.BadRequestException;
import com.example.assest_management_system.exception.ConflictException;
import com.example.assest_management_system.exception.ResourceNotFoundException;
import com.example.assest_management_system.repository.AllocationHistoryRepository;
import com.example.assest_management_system.repository.AssetCategoryRepository;
import com.example.assest_management_system.repository.AssetRepository;
import com.example.assest_management_system.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;
    private final AssetCategoryRepository categoryRepository;
    private final AllocationHistoryRepository historyRepository;
    private final CurrentUserService currentUserService;

    @Transactional
    public AssetResponse create(AssetCreateRequest request) {
        // Store serial numbers trimmed and in capitals, so "lap-001" and "LAP-001" are the same asset
        String serial = request.serialNumber().trim().toUpperCase();

        if (assetRepository.existsBySerialNumberIgnoreCase(serial)) {
            throw new ConflictException("Serial number '" + serial + "' already exists");
        }
        AssetCategory category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category " + request.categoryId() + " not found"));

        Asset asset = new Asset();
        asset.setSerialNumber(serial);
        asset.setStatus(AssetStatus.AVAILABLE);   // a new asset always starts as available stock
        asset.setCategory(category);
        return toResponse(assetRepository.save(asset));
    }

    @Transactional(readOnly = true)
    public PageResponse<AssetResponse> list(AssetStatus status, Long categoryId, Pageable pageable) {
        return PageResponse.from(assetRepository.search(status, categoryId, pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public AssetResponse get(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public AssetResponse updateStatus(Long id, AssetStatus newStatus) {
        Asset asset = findOrThrow(id);

        // The admin may only mark an asset DAMAGED or put it back to AVAILABLE.
        // ALLOCATED is set only by allocating a request, so requests, assets and history never disagree.
        if (newStatus != AssetStatus.DAMAGED && newStatus != AssetStatus.AVAILABLE) {
            throw new BadRequestException("Status can only be set to DAMAGED or AVAILABLE");
        }
        if (asset.getStatus() == AssetStatus.ALLOCATED) {
            throw new ConflictException("Asset is allocated to an employee. Record its return first");
        }
        // Same status again is harmless, so no error. The change is written when the transaction commits.
        asset.setStatus(newStatus);
        return toResponse(asset);
    }

    // ----- Employee: assets I hold right now -----

    @Transactional(readOnly = true)
    public PageResponse<MyAssetResponse> myAssets(Pageable pageable) {
        User employee = currentUserService.getCurrentUser();
        return PageResponse.from(
                historyRepository.findByEmployee_IdAndReturnedAtIsNull(employee.getId(), pageable)
                        .map(h -> new MyAssetResponse(
                                h.getAsset().getId(),
                                h.getAsset().getSerialNumber(),
                                h.getAsset().getCategory().getId(),
                                h.getAsset().getCategory().getCategoryName(),
                                h.getRequest().getId(),
                                h.getAllocatedAt())));
    }

    // ----- Admin reports -----

    // Who held this asset and when
    @Transactional(readOnly = true)
    public PageResponse<AllocationHistoryResponse> history(Long assetId, Pageable pageable) {
        if (!assetRepository.existsById(assetId)) {
            throw new ResourceNotFoundException("Asset " + assetId + " not found");
        }
        return PageResponse.from(historyRepository.findByAsset_Id(assetId, pageable)
                .map(h -> new AllocationHistoryResponse(
                        h.getId(),
                        h.getAsset().getId(),
                        h.getAsset().getSerialNumber(),
                        h.getRequest().getId(),
                        h.getEmployee().getId(),
                        h.getEmployee().getUsername(),
                        h.getAllocatedAt(),
                        h.getReturnedAt())));
    }

    // Assets per status. Statuses with zero assets still appear, with count 0.
    @Transactional(readOnly = true)
    public AssetStatusReportResponse statusReport(Long categoryId) {
        Map<AssetStatus, Long> counts = new EnumMap<>(AssetStatus.class);
        for (AssetStatus s : AssetStatus.values()) {
            counts.put(s, 0L);
        }
        for (StatusCountResponse row : assetRepository.countByStatus(categoryId)) {
            counts.put(row.status(), row.count());
        }
        List<StatusCountResponse> rows = counts.entrySet().stream()
                .map(e -> new StatusCountResponse(e.getKey(), e.getValue()))
                .toList();
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        return new AssetStatusReportResponse(total, rows);
    }

    private Asset findOrThrow(Long id) {
        return assetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Asset " + id + " not found"));
    }

    private AssetResponse toResponse(Asset asset) {
        return new AssetResponse(
                asset.getId(),
                asset.getSerialNumber(),
                asset.getStatus(),
                asset.getCategory().getId(),
                asset.getCategory().getCategoryName());
    }
}
