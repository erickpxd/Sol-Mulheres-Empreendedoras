package com.sol.controller;

import com.sol.dto.EnrollmentAdminResponseDTO;
import com.sol.entity.EnrollmentStatus;
import com.sol.service.EnrollmentService;
import com.sol.util.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Inscricoes", description = "Listagem e exportacao administrativa de inscricoes. Requer role ADMIN.")
@RequestMapping(ApiConstants.API_V1 + "/admin")
public class AdminEnrollmentController {

    private final EnrollmentService enrollmentService;

    @GetMapping("/enrollments")
    @Operation(
            summary = "Listar inscricoes",
            description = "Lista inscricoes com paginacao e filtros opcionais por status, curso e nome/email da usuaria."
    )
    public ResponseEntity<Page<EnrollmentAdminResponseDTO>> findEnrollments(
            @RequestParam(required = false) EnrollmentStatus status,
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) String search,
            Pageable pageable
    ) {
        return ResponseEntity.ok(enrollmentService.findAdminEnrollments(status, courseId, search, pageable));
    }

    @GetMapping("/courses/{courseId}/enrollments")
    @Operation(
            summary = "Listar inscricoes de um curso",
            description = "Lista inscricoes de um curso com paginacao e filtros opcionais por status e nome/email da usuaria."
    )
    public ResponseEntity<Page<EnrollmentAdminResponseDTO>> findEnrollmentsByCourse(
            @PathVariable UUID courseId,
            @RequestParam(required = false) EnrollmentStatus status,
            @RequestParam(required = false) String search,
            Pageable pageable
    ) {
        return ResponseEntity.ok(enrollmentService.findAdminEnrollments(status, courseId, search, pageable));
    }

    @GetMapping("/courses/{courseId}/enrollments/export")
    @Operation(
            summary = "Exportar inscricoes de um curso",
            description = "Gera arquivo Excel com dados da usuaria, perfil empreendedor, curso, status, data e respostas principais do questionario."
    )
    public ResponseEntity<byte[]> exportEnrollmentsByCourse(
            @PathVariable UUID courseId,
            @RequestParam(required = false) EnrollmentStatus status,
            @RequestParam(required = false) String search
    ) {
        byte[] file = enrollmentService.exportAdminEnrollments(courseId, status, search);
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename("inscricoes-curso-" + courseId + ".xlsx")
                .build();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(file);
    }
}
