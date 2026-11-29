package com.example.assest_management_system.service;

import com.example.assest_management_system.dto.PageResponse;
import com.example.assest_management_system.dto.UserCreateRequest;
import com.example.assest_management_system.dto.UserResponse;
import com.example.assest_management_system.dto.UserUpdateRequest;
import com.example.assest_management_system.entity.User;
import com.example.assest_management_system.enums.Role;
import com.example.assest_management_system.exception.BadRequestException;
import com.example.assest_management_system.exception.ConflictException;
import com.example.assest_management_system.exception.ResourceNotFoundException;
import com.example.assest_management_system.repository.UserRepository;
import com.example.assest_management_system.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserService currentUserService;

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new ConflictException("Username '" + username + "' already exists");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email '" + email + "' already exists");
        }
        User manager = resolveManager(request.role(), request.managerId());

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));   // BCrypt hash, never plain text
        user.setRole(request.role());
        user.setManager(manager);
        return toResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(Role role, Pageable pageable) {
        Page<User> page = (role == null)
                ? userRepository.findAll(pageable)
                : userRepository.findByRole(role, pageable);
        return PageResponse.from(page.map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = findOrThrow(id);
        String email = request.email().trim().toLowerCase();

        // An admin who demotes themselves could lock everyone out
        User current = currentUserService.getCurrentUser();
        if (user.getId().equals(current.getId()) && user.getRole() != request.role()) {
            throw new ConflictException("You cannot change your own role");
        }
        // Do not orphan a team
        if (user.getRole() == Role.MANAGER && request.role() != Role.MANAGER
                && userRepository.existsByManager_Id(id)) {
            throw new ConflictException("This manager still has team members. Reassign them first");
        }
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ConflictException("Email '" + email + "' already exists");
        }
        User manager = resolveManager(request.role(), request.managerId());

        // No save() needed: the entity is managed, so changes are written on commit
        user.setEmail(email);
        user.setRole(request.role());
        user.setManager(manager);
        if (request.password() != null) {
            user.setPassword(passwordEncoder.encode(request.password()));
        }
        return toResponse(user);
    }

    // EMPLOYEE must have a MANAGER as manager. ADMIN / MANAGER must have none.
    private User resolveManager(Role role, Long managerId) {
        if (role == Role.EMPLOYEE) {
            if (managerId == null) {
                throw new BadRequestException("An EMPLOYEE must have a managerId");
            }
            User manager = userRepository.findById(managerId)
                    .orElseThrow(() -> new ResourceNotFoundException("Manager " + managerId + " not found"));
            if (manager.getRole() != Role.MANAGER) {
                throw new BadRequestException("User " + managerId + " is not a MANAGER");
            }
            return manager;
        }
        if (managerId != null) {
            throw new BadRequestException("Only an EMPLOYEE can have a manager");
        }
        return null;
    }

    private User findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User " + id + " not found"));
    }

    private UserResponse toResponse(User user) {
        User manager = user.getManager();
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                manager == null ? null : manager.getId(),
                manager == null ? null : manager.getUsername());
    }
}
