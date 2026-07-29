package com.sol.controller;

import com.sol.dto.CourseResponseDTO;
import com.sol.dto.EnrollmentResponseDTO;
import com.sol.service.CourseService;
import com.sol.service.EnrollmentService;
import com.sol.util.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Cursos", description = "Consulta publica de cursos e inscricao autenticada")
@RequestMapping(ApiConstants.API_V1 + "/courses")
public class CourseController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;

    @GetMapping
    @Operation(
            summary = "Listar cursos",
            description = "Endpoint publico com paginacao e filtro opcional por titulo."
    )
    public ResponseEntity<Page<CourseResponseDTO>> findAll(
            @RequestParam(required = false) String titulo,
            Pageable pageable
    ) {
        return ResponseEntity.ok(courseService.findAll(titulo, pageable));
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Buscar curso por ID",
            description = "Endpoint publico para visualizar os dados basicos de um curso."
    )
    public ResponseEntity<CourseResponseDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(courseService.findById(id));
    }

    @PostMapping("/{courseId}/enroll")
    @Operation(
            summary = "Inscrever-se em curso",
            description = "Cria uma inscricao autenticada com status PENDING_QUESTIONNAIRE.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    public ResponseEntity<EnrollmentResponseDTO> enroll(@PathVariable UUID courseId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enrollCurrentUser(courseId));
    }
}
