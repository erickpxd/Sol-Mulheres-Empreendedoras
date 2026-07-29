package com.sol.controller;

import com.sol.dto.ParticipantProfileRequestDTO;
import com.sol.dto.ParticipantProfileResponseDTO;
import com.sol.dto.UserMeResponseDTO;
import com.sol.service.ParticipantProfileService;
import com.sol.service.UserService;
import com.sol.util.ApiConstants;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Usuario Logado", description = "Dados da usuaria autenticada e primeira etapa do cadastro")
@RequestMapping(ApiConstants.API_V1 + "/users")
public class UserController {

    private final UserService userService;
    private final ParticipantProfileService participantProfileService;

    @GetMapping("/me")
    @Operation(
            summary = "Consultar usuario logado",
            description = "Retorna id, nome, email, role e o perfil da participante quando existir."
    )
    public ResponseEntity<UserMeResponseDTO> me() {
        return ResponseEntity.ok(userService.getCurrentUser());
    }

    @GetMapping("/me/participant-profile")
    @Operation(
            summary = "Consultar perfil da participante",
            description = "Retorna a primeira etapa do cadastro da usuaria autenticada."
    )
    public ResponseEntity<ParticipantProfileResponseDTO> getMyParticipantProfile() {
        return ResponseEntity.ok(participantProfileService.findForCurrentUser());
    }

    @PostMapping("/me/participant-profile")
    @Operation(
            summary = "Criar perfil da participante",
            description = "Cria a primeira etapa do cadastro. Cada usuaria pode ter apenas um perfil."
    )
    public ResponseEntity<ParticipantProfileResponseDTO> createMyParticipantProfile(
            @Valid @RequestBody ParticipantProfileRequestDTO request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(participantProfileService.createForCurrentUser(request));
    }

    @PutMapping("/me/participant-profile")
    @Operation(
            summary = "Atualizar perfil da participante",
            description = "Atualiza a primeira etapa do cadastro da propria usuaria autenticada."
    )
    public ResponseEntity<ParticipantProfileResponseDTO> updateMyParticipantProfile(
            @Valid @RequestBody ParticipantProfileRequestDTO request
    ) {
        return ResponseEntity.ok(participantProfileService.updateForCurrentUser(request));
    }
}
