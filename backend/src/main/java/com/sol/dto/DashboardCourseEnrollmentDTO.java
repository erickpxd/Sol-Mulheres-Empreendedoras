package com.sol.dto;

import java.util.UUID;

public record DashboardCourseEnrollmentDTO(
        UUID courseId,
        String courseTitle,
        Long totalEnrollments
) {
}
