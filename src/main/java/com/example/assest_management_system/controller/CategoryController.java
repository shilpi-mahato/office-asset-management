
package com.example.assest_management_system.controller;

import com.example.assest_management_system.dto.CategoryRequest;
import com.example.assest_management_system.dto.CategoryResponse;
import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.service.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService service;

    // ADMIN: Create category
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponse create(
            @Valid @RequestBody CategoryRequest request) {

        return service.create(request);
    }

    // ADMIN, MANAGER, EMPLOYEE: View categories
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','EMPLOYEE')")
    public PageResponse<CategoryResponse> list(
            @PageableDefault(size = 10, sort = "id")
            Pageable pageable) {

        return service.list(pageable);
    }

    // ADMIN: Update category
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CategoryResponse update(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request) {

        return service.update(id, request);
    }
}
