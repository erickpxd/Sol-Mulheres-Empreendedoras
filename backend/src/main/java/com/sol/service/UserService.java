package com.sol.service;

import com.sol.dto.UserMeResponseDTO;
import com.sol.dto.UserResponseDTO;
import com.sol.entity.User;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.UserRepository;
import com.sol.security.AuthenticatedUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AuthenticatedUserService authenticatedUserService;
    private final ParticipantProfileService participantProfileService;

    public User findEntityById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public UserMeResponseDTO getCurrentUser() {
        User user = authenticatedUserService.getCurrentUser();

        return new UserMeResponseDTO(
                user.getId(),
                user.getNome(),
                user.getEmail(),
                user.getRole(),
                participantProfileService.findOptionalByUser(user)
                        .map(participantProfileService::toResponse)
                        .orElse(null)
        );
    }

    public UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getNome(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
