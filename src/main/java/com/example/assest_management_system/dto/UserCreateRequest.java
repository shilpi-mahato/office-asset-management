package com.example.assest_management_system.dto;


import com.example.assest_management_system.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UserCreateRequest(
        @NotBlank(message = "username must not be blank")
        @Size(min = 3, max = 50, message = "username must be 3 to 50 characters")
        @Pattern(regexp = "^\\s*[A-Za-z0-9._-]+\\s*$",
                message = "username may only contain letters, digits, dot, hyphen and underscore")
        String username,

        @NotBlank(message = "email must not be blank")
        @Email(message = "email must be a valid email address")
        @Size(max = 100, message = "email must be at most 100 characters")
        String email,

        @NotBlank(message = "password must not be blank")
        @Size(min = 8, max = 72, message = "password must be 8 to 72 characters")
        String password,

        @NotNull(message = "role is required (ADMIN, MANAGER or EMPLOYEE)")
        Role role,

        // Required for EMPLOYEE, must be empty for ADMIN / MANAGER
        @Positive(message = "managerId must be a positive number")
        Long managerId) {
}
