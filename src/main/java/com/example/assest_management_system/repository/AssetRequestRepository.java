
package com.example.assest_management_system.repository;

import com.example.assest_management_system.entity.AssetRequest;
import com.example.assest_management_system.enums.RequestStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.Optional;

public interface AssetRequestRepository extends JpaRepository<AssetRequest, Long> {

    // Does the employee already have an open request for this category?
    boolean existsByEmployee_IdAndCategory_IdAndStatusIn(
            Long employeeId, Long categoryId, Collection<RequestStatus> statuses);

    // ----- Employee: only their own requests -----

    @EntityGraph(attributePaths = {"employee", "category"})
    Page<AssetRequest> findByEmployee_Id(Long employeeId, Pageable pageable);

    @EntityGraph(attributePaths = {"employee", "category"})
    Optional<AssetRequest> findByIdAndEmployee_Id(Long requestId, Long employeeId);

    // ----- Manager: only requests of their own team -----

    @EntityGraph(attributePaths = {"employee", "category"})
    Optional<AssetRequest> findByIdAndEmployee_Manager_Id(Long requestId, Long managerId);

    // JPQL: team requests, optional status filter (null = all statuses)
    @EntityGraph(attributePaths = {"employee", "category"})
    @Query("""
            SELECT r FROM AssetRequest r
            WHERE r.employee.manager.id = :managerId
              AND (:status IS NULL OR r.status = :status)
            """)
    Page<AssetRequest> findForManager(@Param("managerId") Long managerId,
                                      @Param("status") RequestStatus status,
                                      Pageable pageable);

    // ----- Admin: everything, optional filters -----

    @EntityGraph(attributePaths = {"employee", "category"})
    @Query("""
            SELECT r FROM AssetRequest r
            WHERE (:status IS NULL OR r.status = :status)
              AND (:categoryId IS NULL OR r.category.id = :categoryId)
            """)
    Page<AssetRequest> search(@Param("status") RequestStatus status,
                              @Param("categoryId") Long categoryId,
                              Pageable pageable);

    // Row lock: two admins cannot allocate / return the same request at the same time
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM AssetRequest r WHERE r.id = :id")
    Optional<AssetRequest> findByIdForUpdate(@Param("id") Long id);
}
