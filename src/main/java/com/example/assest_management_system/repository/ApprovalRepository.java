package com.example.assest_management_system.repository;


import com.example.assest_management_system.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ApprovalRepository extends JpaRepository<Approval, Long> {

    Optional<Approval> findByRequest_Id(Long requestId);

    // Used to fill a whole page of requests with two queries instead of one per row
    List<Approval> findByRequest_IdIn(Collection<Long> requestIds);
}

