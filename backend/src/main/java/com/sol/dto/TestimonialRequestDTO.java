package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TestimonialRequestDTO(
        @NotBlank
        @Size(max = 120)
        @Schema(example = "Ana Paula")
        String nome,

        @Size(max = 120)
        @Schema(example = "Empreendedora")
        String cargo,

        @NotBlank
        @Schema(example = "O programa me ajudou a organizar melhor meu negocio.")
        String depoimento,

        @Size(max = 500)
        @Schema(example = "https://cdn.exemplo.com/depoimentos/ana.jpg")
        String fotoUrl
) {
}
