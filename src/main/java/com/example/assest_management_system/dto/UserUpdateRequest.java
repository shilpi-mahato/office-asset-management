package com.example.assest_management_system.dto;


import com.example.assest_management_system.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UserUpdateRequest(
        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be a valid email address")
        @Size(max = 100, message = "email must be at most 100 characters")
        String email,

        @NotNull(message = "role is required (ADMIN, MANAGER or EMPLOYEE)")
        Role role,

        @Positive(message = "managerId must be a positive number")
        Long managerId,

        // Optional: leave out to keep the current password
        @Size(min = 8, max = 72, message = "password must be 8 to 72 characters")
        String password) {
}
