package com.sol.repository;

import com.sol.entity.Enrollment;
import com.sol.entity.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface EnrollmentRepositoryCustom {

    Page<Enrollment> findAdminEnrollments(
            EnrollmentStatus status,
            UUID courseId,
            String search,
            Pageable pageable
    );

    List<Enrollment> findAdminEnrollmentsForExport(
            EnrollmentStatus status,
            UUID courseId,
            String search
    );
}
