package com.sol.dto;

import com.sol.entity.EnrollmentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record EnrollmentResponseDTO(
        UUID id,
        UUID userId,
        UUID courseId,
        String courseTitle,
        LocalDateTime dataInscricao,
        EnrollmentStatus status,
        SocioEconomicQuestionnaireResponseDTO socioEconomicQuestionnaire,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
