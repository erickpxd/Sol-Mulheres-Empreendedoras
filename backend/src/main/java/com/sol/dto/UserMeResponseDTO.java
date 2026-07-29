package com.sol.dto;

import com.sol.entity.Role;

import java.util.UUID;

public record UserMeResponseDTO(
        UUID id,
        String nome,
        String email,
        Role role,
        ParticipantProfileResponseDTO participantProfile
) {
}
