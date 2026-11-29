package com.example.assest_management_system.service;

import com.example.assest_management_system.dto.AssetCreateRequest;
import com.example.assest_management_system.dto.AssetResponse;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.entity.Asset;
import com.example.assest_management_system.entity.AssetCategory;
import com.example.assest_management_system.enums.AssetStatus;
import com.example.assest_management_system.exception.BadRequestException;
import com.example.assest_management_system.exception.ConflictException;
import com.example.assest_management_system.exception.ResourceNotFoundException;
import com.example.assest_management_system.repository.AssetCategoryRepository;
import com.example.assest_management_system.repository.AssetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetRepository assetRepository;
    private final AssetCategoryRepository categoryRepository;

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
