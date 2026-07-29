package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CourseRequestDTO(
        @NotBlank
        @Size(max = 160)
        @Schema(example = "Marketing Digital para Empreendedoras")
        String titulo,

        @NotBlank
        @Schema(example = "Curso introdutorio para melhorar vendas e presenca digital.")
        String descricao,

        @Size(max = 500)
        @Schema(example = "https://cdn.exemplo.com/cursos/marketing.jpg")
        String imagemUrl,

        @NotNull
        @Schema(example = "2026-07-01")
        LocalDate dataInicio,

        @NotNull
        @Schema(example = "2026-07-15")
        LocalDate dataFim,

        @NotNull
        @Min(1)
        @Schema(example = "30")
        Integer vagas
) {
}
