package com.example.assest_management_system.repository;

import com.example.assest_management_system.entity.User;
import com.example.assest_management_system.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    // Does this manager still have team members?
    boolean existsByManager_Id(Long managerId);

    // Load the manager together with each user (avoids one extra query per row)
    @Override
    @EntityGraph(attributePaths = {"manager"})
    Page<User> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"manager"})
    Page<User> findByRole(Role role, Pageable pageable);
}

