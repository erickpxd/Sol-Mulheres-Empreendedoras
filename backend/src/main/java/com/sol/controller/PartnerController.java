package com.sol.controller;

import com.sol.dto.PartnerResponseDTO;
import com.sol.service.PartnerService;
import com.sol.util.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Parceiros", description = "Consulta publica de parceiros")
@RequestMapping(ApiConstants.API_V1 + "/partners")
public class PartnerController {

    private final PartnerService partnerService;

    @GetMapping
    @Operation(
            summary = "Listar parceiros",
            description = "Endpoint publico paginado para exibir parceiros institucionais."
    )
    public ResponseEntity<Page<PartnerResponseDTO>> findAll(Pageable pageable) {
        return ResponseEntity.ok(partnerService.findAll(pageable));
    }
}
