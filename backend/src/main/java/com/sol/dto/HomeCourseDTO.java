package com.sol.dto;

import java.time.LocalDate;
import java.util.UUID;

public record HomeCourseDTO(
        UUID id,
        String titulo,
        String descricao,
        String imagemUrl,
        LocalDate dataInicio,
        LocalDate dataFim,
        Integer vagas
) {
}
