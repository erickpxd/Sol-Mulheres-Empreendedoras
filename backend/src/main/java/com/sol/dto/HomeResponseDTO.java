package com.sol.dto;

import java.util.List;

public record HomeResponseDTO(
        List<HomeCourseDTO> courses,
        List<PartnerResponseDTO> partners,
        List<TestimonialResponseDTO> testimonials,
        HomeMetricsDTO metrics
) {
}
