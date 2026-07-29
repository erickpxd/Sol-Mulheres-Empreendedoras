package com.sol.security;

import com.sol.entity.User;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.UserRepository;
import com.sol.util.EmailNormalizer;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticatedUserService {

    private final UserRepository userRepository;

    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("Authentication required");
        }

        return userRepository.findByEmail(EmailNormalizer.normalize(authentication.getName()))
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }
}
