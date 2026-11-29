package com.example.assest_management_system.controller;

import com.example.assest_management_system.dto.AssetCreateRequest;
import com.example.assest_management_system.dto.AssetResponse;
import com.example.assest_management_system.dto.AssetStatusRequest;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.enums.AssetStatus;
import com.example.assest_management_system.service.AssetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import com.example.assest_management_system.dto.MyAssetResponse;
import com.example.assest_management_system.dto.AllocationHistoryResponse;

@RestController
@RequestMapping("/assets")
@RequiredArgsConstructor
public class AssetController {

    private final AssetService service;

    // The role check is on each method (not the class), because Step 7 adds GET /assets/my for employees



    // ADMIN: View complete allocation history of a particular asset
    @GetMapping("/{id}/history")
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<AllocationHistoryResponse> history(
            @PathVariable Long id,
            @PageableDefault(size = 10, sort = "allocatedAt",
                    direction = org.springframework.data.domain.Sort.Direction.ASC)
            Pageable pageable) {

        return service.history(id, pageable);
    }



    // EMPLOYEE: View assets currently assigned to the logged-in employee
    @GetMapping("/my")
    @PreAuthorize("hasRole('EMPLOYEE')")
    public PageResponse<MyAssetResponse> myAssets(
            @PageableDefault(size = 10, sort = "allocatedAt",
                    direction = org.springframework.data.domain.Sort.Direction.DESC)
            Pageable pageable) {

        return service.myAssets(pageable);
    }



    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AssetResponse create(@Valid @RequestBody AssetCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PageResponse<AssetResponse> list(
            @RequestParam(required = false) AssetStatus status,
            @RequestParam(required = false) Long categoryId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.list(status, categoryId, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AssetResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public AssetResponse updateStatus(@PathVariable Long id, @Valid @RequestBody AssetStatusRequest request) {
        return service.updateStatus(id, request.status());
    }
}
