package com.sol.service;

import com.sol.dto.PartnerRequestDTO;
import com.sol.dto.PartnerResponseDTO;
import com.sol.entity.Partner;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.PartnerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PartnerService {

    private final PartnerRepository partnerRepository;

    public Page<PartnerResponseDTO> findAll(Pageable pageable) {
        return partnerRepository.findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional
    public PartnerResponseDTO create(PartnerRequestDTO request) {
        Partner partner = new Partner();
        applyRequest(partner, request);

        return toResponse(partnerRepository.save(partner));
    }

    @Transactional
    public PartnerResponseDTO update(UUID id, PartnerRequestDTO request) {
        Partner partner = findEntityById(id);
        applyRequest(partner, request);

        return toResponse(partnerRepository.save(partner));
    }

    @Transactional
    public void delete(UUID id) {
        Partner partner = findEntityById(id);
        partnerRepository.delete(partner);
    }

    private Partner findEntityById(UUID id) {
        return partnerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partner not found"));
    }

    private void applyRequest(Partner partner, PartnerRequestDTO request) {
        partner.setNome(request.nome());
        partner.setImagemUrl(request.imagemUrl());
    }

    private PartnerResponseDTO toResponse(Partner partner) {
        return new PartnerResponseDTO(
                partner.getId(),
                partner.getNome(),
                partner.getImagemUrl(),
                partner.getCreatedAt(),
                partner.getUpdatedAt()
        );
    }
}
