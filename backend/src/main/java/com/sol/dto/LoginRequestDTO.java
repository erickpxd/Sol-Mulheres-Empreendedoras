package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank
        @Email
        @Schema(example = "maria@exemplo.com")
        String email,

        @NotBlank
        @Schema(example = "SenhaForte123")
        String senha
) {
}
