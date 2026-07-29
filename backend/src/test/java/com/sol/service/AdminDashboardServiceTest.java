package com.sol.service;

import com.sol.dto.DashboardCourseEnrollmentDTO;
import com.sol.entity.EnrollmentStatus;
import com.sol.entity.Role;
import com.sol.repository.CourseRepository;
import com.sol.repository.EnrollmentRepository;
import com.sol.repository.PartnerRepository;
import com.sol.repository.TestimonialRepository;
import com.sol.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminDashboardServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private PartnerRepository partnerRepository;

    @Mock
    private TestimonialRepository testimonialRepository;

    @InjectMocks
    private AdminDashboardService adminDashboardService;

    @Test
    void returnsDashboardMetrics() {
        UUID courseId = UUID.randomUUID();
        DashboardCourseEnrollmentDTO topCourse = new DashboardCourseEnrollmentDTO(courseId, "Marketing Digital", 20L);
        when(courseRepository.count()).thenReturn(5L);
        when(userRepository.countByRole(Role.CLIENT)).thenReturn(100L);
        when(enrollmentRepository.count()).thenReturn(80L);
        when(enrollmentRepository.countByStatus(EnrollmentStatus.PENDING_QUESTIONNAIRE)).thenReturn(10L);
        when(enrollmentRepository.countByStatus(EnrollmentStatus.COMPLETED)).thenReturn(60L);
        when(enrollmentRepository.countByStatus(EnrollmentStatus.CANCELLED)).thenReturn(10L);
        when(partnerRepository.count()).thenReturn(8L);
        when(testimonialRepository.count()).thenReturn(6L);
        when(enrollmentRepository.countEnrollmentsByCourse()).thenReturn(List.of(topCourse));

        var response = adminDashboardService.getDashboard();

        assertThat(response.totalCursos()).isEqualTo(5L);
        assertThat(response.totalUsuariasClient()).isEqualTo(100L);
        assertThat(response.totalInscricoes()).isEqualTo(80L);
        assertThat(response.totalInscricoesPendentes()).isEqualTo(10L);
        assertThat(response.totalInscricoesConcluidas()).isEqualTo(60L);
        assertThat(response.totalInscricoesCanceladas()).isEqualTo(10L);
        assertThat(response.totalParceiros()).isEqualTo(8L);
        assertThat(response.totalDepoimentos()).isEqualTo(6L);
        assertThat(response.cursoComMaisInscricoes()).isEqualTo(topCourse);
        assertThat(response.inscricoesPorCurso()).containsExactly(topCourse);
    }
}
