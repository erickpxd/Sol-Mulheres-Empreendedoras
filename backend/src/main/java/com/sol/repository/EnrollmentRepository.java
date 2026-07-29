package com.sol.repository;

import com.sol.entity.Enrollment;
import com.sol.entity.EnrollmentStatus;
import com.sol.dto.DashboardCourseEnrollmentDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID>, EnrollmentRepositoryCustom {

    boolean existsByUserIdAndCourseId(UUID userId, UUID courseId);

    boolean existsByCourseId(UUID courseId);

    Optional<Enrollment> findByIdAndUserId(UUID id, UUID userId);

    @EntityGraph(attributePaths = {"user", "course", "socioEconomicQuestionnaire"})
    List<Enrollment> findByCourseId(UUID courseId);

    @Query("select count(distinct e.user.id) from Enrollment e")
    long countDistinctEnrolledUsers();

    long countByStatus(EnrollmentStatus status);

    @Query("""
            select new com.sol.dto.DashboardCourseEnrollmentDTO(
                c.id,
                c.titulo,
                count(e.id)
            )
            from Course c
            left join Enrollment e on e.course = c
            group by c.id, c.titulo
            order by count(e.id) desc, c.titulo asc
            """)
    List<DashboardCourseEnrollmentDTO> countEnrollmentsByCourse();
}
