package com.sol.service;

import com.sol.dto.AdminDashboardResponseDTO;
import com.sol.dto.DashboardCourseEnrollmentDTO;
import com.sol.entity.EnrollmentStatus;
import com.sol.entity.Role;
import com.sol.repository.CourseRepository;
import com.sol.repository.EnrollmentRepository;
import com.sol.repository.PartnerRepository;
import com.sol.repository.TestimonialRepository;
import com.sol.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final PartnerRepository partnerRepository;
    private final TestimonialRepository testimonialRepository;

    public AdminDashboardResponseDTO getDashboard() {
        List<DashboardCourseEnrollmentDTO> enrollmentsByCourse = enrollmentRepository.countEnrollmentsByCourse();

        return new AdminDashboardResponseDTO(
                courseRepository.count(),
                userRepository.countByRole(Role.CLIENT),
                enrollmentRepository.count(),
                enrollmentRepository.countByStatus(EnrollmentStatus.PENDING_QUESTIONNAIRE),
                enrollmentRepository.countByStatus(EnrollmentStatus.COMPLETED),
                enrollmentRepository.countByStatus(EnrollmentStatus.CANCELLED),
                partnerRepository.count(),
                testimonialRepository.count(),
                enrollmentsByCourse.isEmpty() ? null : enrollmentsByCourse.get(0),
                enrollmentsByCourse
        );
    }
}
