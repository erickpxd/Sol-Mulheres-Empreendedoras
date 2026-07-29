package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record CourseResponseDTO(
        @Schema(example = "2f4d7f4e-7f86-4c53-8d4c-6d64f09c78cf")
        UUID id,
        @Schema(example = "Marketing Digital para Empreendedoras")
        String titulo,
        @Schema(example = "Curso introdutorio para melhorar vendas e presenca digital.")
        String descricao,
        @Schema(example = "https://cdn.exemplo.com/cursos/marketing.jpg")
        String imagemUrl,
        @Schema(example = "2026-07-01")
        LocalDate dataInicio,
        @Schema(example = "2026-07-15")
        LocalDate dataFim,
        @Schema(example = "30")
        Integer vagas,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
