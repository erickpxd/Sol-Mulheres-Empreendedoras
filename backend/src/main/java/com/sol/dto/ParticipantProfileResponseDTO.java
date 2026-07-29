package com.sol.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record ParticipantProfileResponseDTO(
        UUID id,
        UUID userId,
        String nomeCompleto,
        String email,
        String telefone,
        String cpf,
        LocalDate dataNascimento,
        Integer idade,
        String rua,
        String bairro,
        String cidade,
        String cep,
        String nivelEscolaridade,
        String nomeEmpresa,
        String cnpj,
        String segmento,
        String produtosOuServicos,
        Boolean aceiteLgpd,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
