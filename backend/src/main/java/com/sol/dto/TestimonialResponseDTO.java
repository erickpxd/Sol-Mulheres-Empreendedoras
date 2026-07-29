package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

public record TestimonialResponseDTO(
        @Schema(example = "68dbd50c-b0c7-4b9e-b2f4-2cb0d4cbf51c")
        UUID id,
        @Schema(example = "Ana Paula")
        String nome,
        @Schema(example = "Empreendedora")
        String cargo,
        @Schema(example = "O programa me ajudou a organizar melhor meu negocio.")
        String depoimento,
        @Schema(example = "https://cdn.exemplo.com/depoimentos/ana.jpg")
        String fotoUrl,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
