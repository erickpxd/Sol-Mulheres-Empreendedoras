package com.sol.controller;

import com.sol.dto.AdminDashboardResponseDTO;
import com.sol.service.AdminDashboardService;
import com.sol.util.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Dashboard", description = "Indicadores administrativos agregados. Requer role ADMIN.")
@RequestMapping(ApiConstants.API_V1 + "/admin/dashboard")
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    @GetMapping
    @Operation(
            summary = "Consultar dashboard administrativo",
            description = "Retorna totais de cursos, usuarias, inscricoes, parceiros, depoimentos e ranking de inscricoes por curso."
    )
    public ResponseEntity<AdminDashboardResponseDTO> getDashboard() {
        return ResponseEntity.ok(adminDashboardService.getDashboard());
    }
}
