package com.sol.service;

import com.sol.TestFixtures;
import com.sol.dto.TestimonialRequestDTO;
import com.sol.entity.Testimonial;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.TestimonialRepository;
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
class TestimonialServiceTest {

    @Mock
    private TestimonialRepository testimonialRepository;

    @InjectMocks
    private TestimonialService testimonialService;

    @Test
    void listsTestimonialsAsDtos() {
        var pageable = PageRequest.of(0, 10);
        when(testimonialRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(TestFixtures.testimonial(UUID.randomUUID()))));

        var response = testimonialService.findAll(pageable);

        assertThat(response.getContent()).hasSize(1);
        assertThat(response.getContent().get(0).nome()).isEqualTo("Ana");
    }

    @Test
    void createsTestimonial() {
        when(testimonialRepository.save(any(Testimonial.class))).thenAnswer(invocation -> {
            Testimonial testimonial = invocation.getArgument(0);
            testimonial.setId(UUID.randomUUID());
            return testimonial;
        });

        var response = testimonialService.create(new TestimonialRequestDTO(
                "Ana",
                "Empreendedora",
                "O programa ajudou meu negocio.",
                "https://cdn.example.com/ana.jpg"
        ));

        assertThat(response.nome()).isEqualTo("Ana");
        assertThat(response.cargo()).isEqualTo("Empreendedora");
        assertThat(response.depoimento()).isEqualTo("O programa ajudou meu negocio.");
    }

    @Test
    void updatesTestimonial() {
        UUID id = UUID.randomUUID();
        Testimonial testimonial = TestFixtures.testimonial(id);
        when(testimonialRepository.findById(id)).thenReturn(Optional.of(testimonial));
        when(testimonialRepository.save(testimonial)).thenReturn(testimonial);

        var response = testimonialService.update(id, new TestimonialRequestDTO(
                "Ana Lima",
                "CEO",
                "Cresci com o projeto.",
                null
        ));

        assertThat(response.nome()).isEqualTo("Ana Lima");
        assertThat(response.cargo()).isEqualTo("CEO");
        assertThat(response.fotoUrl()).isNull();
    }

    @Test
    void deletesTestimonial() {
        UUID id = UUID.randomUUID();
        Testimonial testimonial = TestFixtures.testimonial(id);
        when(testimonialRepository.findById(id)).thenReturn(Optional.of(testimonial));

        testimonialService.delete(id);

        verify(testimonialRepository).delete(testimonial);
    }

    @Test
    void updateFailsWhenTestimonialDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(testimonialRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> testimonialService.update(id, new TestimonialRequestDTO("Ana", null, "Texto", null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Testimonial not found");
    }
}
