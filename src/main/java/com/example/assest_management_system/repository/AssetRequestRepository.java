
package com.example.assest_management_system.repository;

import com.example.assest_management_system.entity.AssetRequest;
import com.example.assest_management_system.enums.RequestStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;

public interface AssetRequestRepository
        extends JpaRepository<AssetRequest, Long> {

    // Check whether an employee already has an open request
    // for the same asset category.
    boolean existsByEmployee_IdAndCategory_IdAndStatusIn(
            Long employeeId,
            Long categoryId,
            Collection<RequestStatus> statuses
    );

    // Fetch all requests raised by a particular employee.
    // Supports pagination and sorting.
    Page<AssetRequest> findByEmployee_Id(
            Long employeeId,
            Pageable pageable
    );

    // Fetch a particular request belonging to a particular employee.
    // Prevents employees from accessing another employee's request.
    java.util.Optional<AssetRequest> findByIdAndEmployee_Id(
            Long requestId,
            Long employeeId
    );
}
