package com.sol.service;

import com.sol.dto.HomeCourseDTO;
import com.sol.dto.HomeMetricsDTO;
import com.sol.dto.HomeResponseDTO;
import com.sol.dto.PartnerResponseDTO;
import com.sol.dto.TestimonialResponseDTO;
import com.sol.entity.Course;
import com.sol.entity.EnrollmentStatus;
import com.sol.entity.Partner;
import com.sol.entity.Testimonial;
import com.sol.repository.CourseRepository;
import com.sol.repository.EnrollmentRepository;
import com.sol.repository.PartnerRepository;
import com.sol.repository.TestimonialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class HomeService {

    private final CourseRepository courseRepository;
    private final PartnerRepository partnerRepository;
    private final TestimonialRepository testimonialRepository;
    private final EnrollmentRepository enrollmentRepository;

    public HomeResponseDTO getHome() {
        return new HomeResponseDTO(
                courseRepository.findTop6ByOrderByCreatedAtDesc()
                        .stream()
                        .map(this::toHomeCourse)
                        .toList(),
                partnerRepository.findTop8ByOrderByCreatedAtDesc()
                        .stream()
                        .map(this::toPartnerResponse)
                        .toList(),
                testimonialRepository.findTop6ByOrderByCreatedAtDesc()
                        .stream()
                        .map(this::toTestimonialResponse)
                        .toList(),
                new HomeMetricsDTO(
                        courseRepository.count(),
                        enrollmentRepository.countDistinctEnrolledUsers(),
                        enrollmentRepository.countByStatus(EnrollmentStatus.COMPLETED)
                )
        );
    }

    private HomeCourseDTO toHomeCourse(Course course) {
        return new HomeCourseDTO(
                course.getId(),
                course.getTitulo(),
                course.getDescricao(),
                course.getImagemUrl(),
                course.getDataInicio(),
                course.getDataFim(),
                course.getVagas()
        );
    }

    private PartnerResponseDTO toPartnerResponse(Partner partner) {
        return new PartnerResponseDTO(
                partner.getId(),
                partner.getNome(),
                partner.getImagemUrl(),
                partner.getCreatedAt(),
                partner.getUpdatedAt()
        );
    }

    private TestimonialResponseDTO toTestimonialResponse(Testimonial testimonial) {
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
