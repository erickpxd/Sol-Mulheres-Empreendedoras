package com.sol.controller;

import com.sol.dto.TestimonialRequestDTO;
import com.sol.dto.TestimonialResponseDTO;
import com.sol.service.TestimonialService;
import com.sol.util.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin - Depoimentos", description = "CRUD administrativo de depoimentos. Requer role ADMIN.")
@RequestMapping(ApiConstants.API_V1 + "/admin/testimonials")
public class AdminTestimonialController {

    private final TestimonialService testimonialService;

    @PostMapping
    @Operation(summary = "Criar depoimento", description = "Cria um depoimento para exibicao publica. Apenas ADMIN.")
    public ResponseEntity<TestimonialResponseDTO> create(@Valid @RequestBody TestimonialRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(testimonialService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar depoimento", description = "Atualiza um depoimento existente. Apenas ADMIN.")
    public ResponseEntity<TestimonialResponseDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody TestimonialRequestDTO request
    ) {
        return ResponseEntity.ok(testimonialService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover depoimento", description = "Remove um depoimento existente. Apenas ADMIN.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        testimonialService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
