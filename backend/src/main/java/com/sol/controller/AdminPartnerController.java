package com.sol.controller;

import com.sol.dto.PartnerRequestDTO;
import com.sol.dto.PartnerResponseDTO;
import com.sol.service.PartnerService;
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
@Tag(name = "Admin - Parceiros", description = "CRUD administrativo de parceiros. Requer role ADMIN.")
@RequestMapping(ApiConstants.API_V1 + "/admin/partners")
public class AdminPartnerController {

    private final PartnerService partnerService;

    @PostMapping
    @Operation(summary = "Criar parceiro", description = "Cria um parceiro institucional. Apenas ADMIN.")
    public ResponseEntity<PartnerResponseDTO> create(@Valid @RequestBody PartnerRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(partnerService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar parceiro", description = "Atualiza um parceiro institucional. Apenas ADMIN.")
    public ResponseEntity<PartnerResponseDTO> update(
            @PathVariable UUID id,
            @Valid @RequestBody PartnerRequestDTO request
    ) {
        return ResponseEntity.ok(partnerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover parceiro", description = "Remove um parceiro institucional. Apenas ADMIN.")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        partnerService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
