package com.example.assest_management_system.repository;


import com.example.assest_management_system.entity.AllocationHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface AllocationHistoryRepository extends JpaRepository<AllocationHistory, Long> {

    @EntityGraph(attributePaths = {"asset"})
    List<AllocationHistory> findByRequest_IdIn(Collection<Long> requestIds);

    @EntityGraph(attributePaths = {"asset"})
    Optional<AllocationHistory> findByRequest_Id(Long requestId);

    // The allocation that has not been returned yet
    Optional<AllocationHistory> findByRequest_IdAndReturnedAtIsNull(Long requestId);

    // Full history of one asset
    @EntityGraph(attributePaths = {"asset", "employee"})
    Page<AllocationHistory> findByAsset_Id(Long assetId, Pageable pageable);

    // Assets an employee holds right now
    @EntityGraph(attributePaths = {"asset", "asset.category"})
    Page<AllocationHistory> findByEmployee_IdAndReturnedAtIsNull(Long employeeId, Pageable pageable);
}

