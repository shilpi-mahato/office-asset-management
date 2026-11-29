package com.example.assest_management_system.security;

import com.example.assest_management_system.entity.User;
import com.example.assest_management_system.exception.ResourceNotFoundException;
import com.example.assest_management_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

// Single place that turns "the JWT principal" into the User row.
// Services use this so the identity always comes from the token, never from a request parameter.
@Component
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new ResourceNotFoundException("Logged-in user not found");
        }
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found"));
    }
}
