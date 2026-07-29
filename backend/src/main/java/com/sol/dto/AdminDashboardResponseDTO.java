package com.sol.dto;

import java.util.List;

public record AdminDashboardResponseDTO(
        Long totalCursos,
        Long totalUsuariasClient,
        Long totalInscricoes,
        Long totalInscricoesPendentes,
        Long totalInscricoesConcluidas,
        Long totalInscricoesCanceladas,
        Long totalParceiros,
        Long totalDepoimentos,
        DashboardCourseEnrollmentDTO cursoComMaisInscricoes,
        List<DashboardCourseEnrollmentDTO> inscricoesPorCurso
) {
}
