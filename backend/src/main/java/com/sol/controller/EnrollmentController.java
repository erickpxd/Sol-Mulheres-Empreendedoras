package com.sol.controller;

import com.sol.dto.EnrollmentResponseDTO;
import com.sol.dto.SocioEconomicQuestionnaireRequestDTO;
import com.sol.service.EnrollmentService;
import com.sol.util.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Inscricoes", description = "Fluxo autenticado da segunda etapa de inscricao")
@RequestMapping(ApiConstants.API_V1 + "/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping("/{enrollmentId}/questionnaire")
    @Operation(
            summary = "Responder questionario socioeconomico",
            description = "Preenche a segunda etapa da inscricao. Exige que a inscricao pertenca a usuaria autenticada e que o perfil da participante ja exista."
    )
    public ResponseEntity<EnrollmentResponseDTO> answerQuestionnaire(
            @PathVariable UUID enrollmentId,
            @Valid @RequestBody SocioEconomicQuestionnaireRequestDTO request
    ) {
        return ResponseEntity.ok(enrollmentService.answerQuestionnaire(enrollmentId, request));
    }
}
