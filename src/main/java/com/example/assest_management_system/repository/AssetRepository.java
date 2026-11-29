package com.example.assest_management_system.repository;

import com.example.assest_management_system.entity.Asset;
import com.example.assest_management_system.enums.AssetStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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
}
