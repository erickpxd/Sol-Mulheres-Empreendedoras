package com.sol.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record EnrollmentRequestDTO(
        @NotNull
        UUID courseId
) {
}
