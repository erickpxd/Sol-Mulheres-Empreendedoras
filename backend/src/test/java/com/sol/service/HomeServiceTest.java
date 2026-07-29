package com.sol.service;

import com.sol.TestFixtures;
import com.sol.entity.EnrollmentStatus;
import com.sol.repository.CourseRepository;
import com.sol.repository.EnrollmentRepository;
import com.sol.repository.PartnerRepository;
import com.sol.repository.TestimonialRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HomeServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private PartnerRepository partnerRepository;

    @Mock
    private TestimonialRepository testimonialRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private HomeService homeService;

    @Test
    void returnsLimitedListsAndPublicMetrics() {
        when(courseRepository.findTop6ByOrderByCreatedAtDesc()).thenReturn(List.of(
                TestFixtures.course(UUID.randomUUID()),
                TestFixtures.course(UUID.randomUUID())
        ));
        when(partnerRepository.findTop8ByOrderByCreatedAtDesc()).thenReturn(List.of(
                TestFixtures.partner(UUID.randomUUID())
        ));
        when(testimonialRepository.findTop6ByOrderByCreatedAtDesc()).thenReturn(List.of(
                TestFixtures.testimonial(UUID.randomUUID())
        ));
        when(courseRepository.count()).thenReturn(12L);
        when(enrollmentRepository.countDistinctEnrolledUsers()).thenReturn(40L);
        when(enrollmentRepository.countByStatus(EnrollmentStatus.COMPLETED)).thenReturn(25L);

        var response = homeService.getHome();

        assertThat(response.courses()).hasSize(2);
        assertThat(response.partners()).hasSize(1);
        assertThat(response.testimonials()).hasSize(1);
        assertThat(response.metrics().totalCursos()).isEqualTo(12L);
        assertThat(response.metrics().totalMulheresInscritas()).isEqualTo(40L);
        assertThat(response.metrics().totalInscricoesConcluidas()).isEqualTo(25L);
        verify(courseRepository).findTop6ByOrderByCreatedAtDesc();
        verify(partnerRepository).findTop8ByOrderByCreatedAtDesc();
        verify(testimonialRepository).findTop6ByOrderByCreatedAtDesc();
    }
}
