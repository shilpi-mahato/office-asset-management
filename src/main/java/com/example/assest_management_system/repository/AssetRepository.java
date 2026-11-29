package com.example.assest_management_system.repository;

import com.example.assest_management_system.dto.StatusCountResponse;
import com.example.assest_management_system.entity.Asset;
import com.example.assest_management_system.enums.AssetStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    // Derived query: is this serial number already used? (ignores upper/lower case)
    boolean existsBySerialNumberIgnoreCase(String serialNumber);

    // JPQL query: both filters are optional. A null filter means "do not filter on this".
    // The entity graph loads each asset's category in the same query (avoids one extra query per row).
    @EntityGraph(attributePaths = {"category"})
    @Query("""
            SELECT a FROM Asset a
            WHERE (:status IS NULL OR a.status = :status)
              AND (:categoryId IS NULL OR a.category.id = :categoryId)
            """)
    Page<Asset> search(@Param("status") AssetStatus status,
                       @Param("categoryId") Long categoryId,
                       Pageable pageable);

    // Row lock: two allocations cannot grab the same asset at the same time
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM Asset a WHERE a.id = :id")
    Optional<Asset> findByIdForUpdate(@Param("id") Long id);

    // Report: how many assets per status (optionally for one category)
    @Query("""
            SELECT new com.example.assest_management_system.dto.StatusCountResponse(a.status, COUNT(a))
            FROM Asset a
            WHERE (:categoryId IS NULL OR a.category.id = :categoryId)
            GROUP BY a.status
            """)
    List<StatusCountResponse> countByStatus(@Param("categoryId") Long categoryId);
}
