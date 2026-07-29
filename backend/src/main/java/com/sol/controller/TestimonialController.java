package com.sol.controller;

import com.sol.dto.TestimonialResponseDTO;
import com.sol.service.TestimonialService;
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
@Tag(name = "Depoimentos", description = "Consulta publica de depoimentos")
@RequestMapping(ApiConstants.API_V1 + "/testimonials")
public class TestimonialController {

    private final TestimonialService testimonialService;

    @GetMapping
    @Operation(
            summary = "Listar depoimentos",
            description = "Endpoint publico paginado para exibir depoimentos na plataforma."
    )
    public ResponseEntity<Page<TestimonialResponseDTO>> findAll(Pageable pageable) {
        return ResponseEntity.ok(testimonialService.findAll(pageable));
    }
}
