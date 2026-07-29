package com.sol.service;

import com.sol.dto.ParticipantProfileRequestDTO;
import com.sol.dto.ParticipantProfileResponseDTO;
import com.sol.entity.ParticipantProfile;
import com.sol.entity.User;
import com.sol.exception.ConflictException;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.ParticipantProfileRepository;
import com.sol.security.AuthenticatedUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ParticipantProfileService {

    private final ParticipantProfileRepository participantProfileRepository;
    private final AuthenticatedUserService authenticatedUserService;

    public ParticipantProfileResponseDTO findForCurrentUser() {
        User user = authenticatedUserService.getCurrentUser();
        ParticipantProfile profile = findEntityByUser(user);
        return toResponse(profile);
    }

    public boolean existsForUser(User user) {
        return participantProfileRepository.findByUserId(user.getId()).isPresent();
    }

    public Optional<ParticipantProfile> findOptionalByUser(User user) {
        return participantProfileRepository.findByUserId(user.getId());
    }

    @Transactional
    public ParticipantProfileResponseDTO createForCurrentUser(ParticipantProfileRequestDTO request) {
        User user = authenticatedUserService.getCurrentUser();

        if (participantProfileRepository.findByUserId(user.getId()).isPresent()) {
            throw new ConflictException("Participant profile already exists for this user");
        }

        if (participantProfileRepository.existsByCpf(request.cpf())) {
            throw new ConflictException("CPF already registered");
        }

        ParticipantProfile profile = new ParticipantProfile();
        profile.setUser(user);
        applyRequest(profile, request);

        return toResponse(participantProfileRepository.save(profile));
    }

    @Transactional
    public ParticipantProfileResponseDTO updateForCurrentUser(ParticipantProfileRequestDTO request) {
        User user = authenticatedUserService.getCurrentUser();
        ParticipantProfile profile = findEntityByUser(user);

        participantProfileRepository.findByCpf(request.cpf())
                .filter(existingProfile -> !existingProfile.getId().equals(profile.getId()))
                .ifPresent(existingProfile -> {
                    throw new ConflictException("CPF already registered");
                });

        applyRequest(profile, request);

        return toResponse(participantProfileRepository.save(profile));
    }

    private ParticipantProfile findEntityByUser(User user) {
        return participantProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Participant profile not found for current user"));
    }

    public ParticipantProfileResponseDTO toResponse(ParticipantProfile profile) {
        return new ParticipantProfileResponseDTO(
                profile.getId(),
                profile.getUser().getId(),
                profile.getNomeCompleto(),
                profile.getEmail(),
                profile.getTelefone(),
                profile.getCpf(),
                profile.getDataNascimento(),
                profile.getIdade(),
                profile.getRua(),
                profile.getBairro(),
                profile.getCidade(),
                profile.getCep(),
                profile.getNivelEscolaridade(),
                profile.getNomeEmpresa(),
                profile.getCnpj(),
                profile.getSegmento(),
                profile.getProdutosOuServicos(),
                profile.getAceiteLgpd(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }

    private void applyRequest(ParticipantProfile profile, ParticipantProfileRequestDTO request) {
        profile.setNomeCompleto(request.nomeCompleto());
        profile.setEmail(request.email());
        profile.setTelefone(request.telefone());
        profile.setCpf(request.cpf());
        profile.setDataNascimento(request.dataNascimento());
        profile.setIdade(request.idade());
        profile.setRua(request.rua());
        profile.setBairro(request.bairro());
        profile.setCidade(request.cidade());
        profile.setCep(request.cep());
        profile.setNivelEscolaridade(request.nivelEscolaridade());
        profile.setNomeEmpresa(request.nomeEmpresa());
        profile.setCnpj(request.cnpj());
        profile.setSegmento(request.segmento());
        profile.setProdutosOuServicos(request.produtosOuServicos());
        profile.setAceiteLgpd(request.aceiteLgpd());
    }
}
