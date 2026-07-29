package com.sol.controller;

import com.sol.dto.HomeResponseDTO;
import com.sol.service.HomeService;
import com.sol.util.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Home", description = "Dados publicos agregados para a landing page")
@RequestMapping(ApiConstants.API_V1 + "/home")
public class HomeController {

    private final HomeService homeService;

    @GetMapping
    @Operation(
            summary = "Consultar dados da home",
            description = "Endpoint publico que retorna cursos recentes, parceiros, depoimentos e metricas publicas simples."
    )
    public ResponseEntity<HomeResponseDTO> getHome() {
        return ResponseEntity.ok(homeService.getHome());
    }
}
