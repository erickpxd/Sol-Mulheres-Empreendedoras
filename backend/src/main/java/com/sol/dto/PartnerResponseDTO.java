package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

public record PartnerResponseDTO(
        @Schema(example = "c8e16fb8-0e65-4a50-a68c-78d2ef80b5b0")
        UUID id,
        @Schema(example = "Instituto Parceiro")
        String nome,
        @Schema(example = "https://cdn.exemplo.com/parceiros/instituto.png")
        String imagemUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
