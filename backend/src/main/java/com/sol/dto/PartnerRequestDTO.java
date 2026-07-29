package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PartnerRequestDTO(
        @NotBlank
        @Size(max = 160)
        @Schema(example = "Instituto Parceiro")
        String nome,

        @Size(max = 500)
        @Schema(example = "https://cdn.exemplo.com/parceiros/instituto.png")
        String imagemUrl
) {
}
