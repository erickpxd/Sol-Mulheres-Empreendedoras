package com.sol.service;

import com.sol.dto.TestimonialRequestDTO;
import com.sol.dto.TestimonialResponseDTO;
import com.sol.entity.Testimonial;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.TestimonialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TestimonialService {

    private final TestimonialRepository testimonialRepository;

    public Page<TestimonialResponseDTO> findAll(Pageable pageable) {
        return testimonialRepository.findAll(pageable)
                .map(this::toResponse);
    }

    @Transactional
    public TestimonialResponseDTO create(TestimonialRequestDTO request) {
        Testimonial testimonial = new Testimonial();
        applyRequest(testimonial, request);

        return toResponse(testimonialRepository.save(testimonial));
    }

    @Transactional
    public TestimonialResponseDTO update(UUID id, TestimonialRequestDTO request) {
        Testimonial testimonial = findEntityById(id);
        applyRequest(testimonial, request);

        return toResponse(testimonialRepository.save(testimonial));
    }

    @Transactional
    public void delete(UUID id) {
        Testimonial testimonial = findEntityById(id);
        testimonialRepository.delete(testimonial);
    }

    private Testimonial findEntityById(UUID id) {
        return testimonialRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Testimonial not found"));
    }

    private void applyRequest(Testimonial testimonial, TestimonialRequestDTO request) {
        testimonial.setNome(request.nome());
        testimonial.setCargo(request.cargo());
        testimonial.setDepoimento(request.depoimento());
        testimonial.setFotoUrl(request.fotoUrl());
    }

    private TestimonialResponseDTO toResponse(Testimonial testimonial) {
        return new TestimonialResponseDTO(
                testimonial.getId(),
                testimonial.getNome(),
                testimonial.getCargo(),
                testimonial.getDepoimento(),
                testimonial.getFotoUrl(),
                testimonial.getCreatedAt(),
                testimonial.getUpdatedAt()
        );
    }
}
