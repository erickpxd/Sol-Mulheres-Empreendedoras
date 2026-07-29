package com.sol.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ParticipantProfileRequestDTO(
        @NotBlank
        @Size(max = 160)
        @Schema(example = "Maria Silva Santos")
        String nomeCompleto,

        @NotBlank
        @Email
        @Size(max = 180)
        @Schema(example = "maria@exemplo.com")
        String email,

        @NotBlank
        @Pattern(regexp = "^(\\+?\\d{10,15}|\\(?\\d{2}\\)?\\s?9?\\d{4}-?\\d{4})$", message = "must be a valid phone number")
        @Size(max = 30)
        @Schema(example = "81999990000")
        String telefone,

        @NotBlank
        @Pattern(regexp = "^(\\d{11}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2})$", message = "must be a valid CPF format")
        @Size(max = 14)
        @Schema(example = "12345678901")
        String cpf,

        @NotNull
        @Schema(example = "1990-05-20")
        LocalDate dataNascimento,

        @NotNull
        @Min(0)
        @Schema(example = "36")
        Integer idade,

        @NotBlank
        @Size(max = 180)
        @Schema(example = "Rua das Flores, 100")
        String rua,

        @NotBlank
        @Size(max = 120)
        @Schema(example = "Boa Vista")
        String bairro,

        @NotBlank
        @Size(max = 120)
        @Schema(example = "Recife")
        String cidade,

        @NotBlank
        @Pattern(regexp = "^(\\d{8}|\\d{5}-\\d{3})$", message = "must be a valid CEP format")
        @Size(max = 12)
        @Schema(example = "50000000")
        String cep,

        @NotBlank
        @Size(max = 80)
        @Schema(example = "Ensino medio completo")
        String nivelEscolaridade,

        @Size(max = 180)
        @Schema(example = "Doces da Maria")
        String nomeEmpresa,

        @Size(max = 18)
        @Pattern(regexp = "^(|\\d{14}|\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2})$", message = "must be a valid CNPJ format")
        @Schema(example = "12345678000190")
        String cnpj,

        @Size(max = 120)
        @Schema(example = "Alimentacao")
        String segmento,

        @Schema(example = "Bolos, doces e salgados sob encomenda")
        String produtosOuServicos,

        @NotNull
        @AssertTrue
        @Schema(example = "true")
        Boolean aceiteLgpd
) {
}
