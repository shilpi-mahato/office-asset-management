package com.example.assest_management_system.dto;

import com.example.assest_management_system.enums.Role;

// Never contains the password or its hash
public record UserResponse(
        Long id,
        String username,
        String email,
        Role role,
        Long managerId,
        String managerUsername) {
}
