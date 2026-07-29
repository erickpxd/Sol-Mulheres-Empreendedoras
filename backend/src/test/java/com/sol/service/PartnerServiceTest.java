package com.sol.service;

import com.sol.TestFixtures;
import com.sol.dto.PartnerRequestDTO;
import com.sol.entity.Partner;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.PartnerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PartnerServiceTest {

    @Mock
    private PartnerRepository partnerRepository;

    @InjectMocks
    private PartnerService partnerService;

    @Test
    void listsPartnersAsDtos() {
        var pageable = PageRequest.of(0, 10);
        when(partnerRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(TestFixtures.partner(UUID.randomUUID()))));

        var response = partnerService.findAll(pageable);

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).nome()).isEqualTo("Parceiro SOL");
    }

    @Test
    void createsPartner() {
        when(partnerRepository.save(any(Partner.class))).thenAnswer(invocation -> {
            Partner partner = invocation.getArgument(0);
            partner.setId(UUID.randomUUID());
            return partner;
        });

        var response = partnerService.create(new PartnerRequestDTO("Parceiro", "https://cdn.example.com/p.jpg"));

        assertThat(response.nome()).isEqualTo("Parceiro");
        assertThat(response.imagemUrl()).isEqualTo("https://cdn.example.com/p.jpg");
    }

    @Test
    void updatesPartner() {
        UUID id = UUID.randomUUID();
        Partner partner = TestFixtures.partner(id);
        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));
        when(partnerRepository.save(partner)).thenReturn(partner);

        var response = partnerService.update(id, new PartnerRequestDTO("Novo parceiro", null));

        assertThat(response.nome()).isEqualTo("Novo parceiro");
        assertThat(response.imagemUrl()).isNull();
    }

    @Test
    void deletesPartner() {
        UUID id = UUID.randomUUID();
        Partner partner = TestFixtures.partner(id);
        when(partnerRepository.findById(id)).thenReturn(Optional.of(partner));

        partnerService.delete(id);

        verify(partnerRepository).delete(partner);
    }

    @Test
    void deleteFailsWhenPartnerDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(partnerRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> partnerService.delete(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Partner not found");
    }
}
