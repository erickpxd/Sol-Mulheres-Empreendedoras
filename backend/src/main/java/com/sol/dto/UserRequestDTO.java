package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(
        @NotBlank
        @Size(max = 120)
        @Schema(example = "Maria Silva")
        String nome,

        @NotBlank
        @Email
        @Size(max = 180)
        @Schema(example = "maria@exemplo.com")
        String email,

        @NotBlank
        @Size(min = 8, max = 120)
        @Schema(example = "SenhaForte123")
        String senha
) {
}
