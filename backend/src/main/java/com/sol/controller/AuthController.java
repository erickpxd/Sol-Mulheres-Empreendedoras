package com.sol.controller;

import com.sol.dto.AuthResponseDTO;
import com.sol.dto.LoginRequestDTO;
import com.sol.dto.UserRequestDTO;
import com.sol.dto.UserResponseDTO;
import com.sol.service.AuthService;
import com.sol.util.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Autenticacao", description = "Endpoints publicos para cadastro e login de usuarias")
@RequestMapping(ApiConstants.API_V1 + "/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(
            summary = "Cadastrar usuaria",
            description = "Cria uma conta com role CLIENT por padrao. Endpoint publico."
    )
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody UserRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(
            summary = "Autenticar usuaria",
            description = "Valida email e senha e retorna um token JWT Bearer."
    )
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
