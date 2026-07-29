package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record AuthResponseDTO(
        @Schema(example = "eyJhbGciOiJIUzI1NiJ9...")
        String accessToken,
        @Schema(example = "Bearer")
        String tokenType,
        @Schema(example = "7200")
        Long expiresIn
) {
}
