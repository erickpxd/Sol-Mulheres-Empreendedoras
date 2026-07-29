package com.sol.repository;

import com.sol.entity.Enrollment;
import com.sol.entity.EnrollmentStatus;
import com.sol.dto.DashboardCourseEnrollmentDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<Enrollment, UUID> {

    boolean existsByUserIdAndCourseId(UUID userId, UUID courseId);

    boolean existsByCourseId(UUID courseId);

    Optional<Enrollment> findByIdAndUserId(UUID id, UUID userId);

    @EntityGraph(attributePaths = {"user", "course", "socioEconomicQuestionnaire"})
    List<Enrollment> findByCourseId(UUID courseId);

    @EntityGraph(attributePaths = {"user", "user.participantProfile", "course", "socioEconomicQuestionnaire"})
    @Query(
            value = """
                    select e
                    from Enrollment e
                    join e.user u
                    join e.course c
                    where (:status is null or e.status = :status)
                      and (:courseId is null or c.id = :courseId)
                      and (
                        :search is null
                        or lower(u.nome) like lower(concat('%', :search, '%'))
                        or lower(u.email) like lower(concat('%', :search, '%'))
                      )
                    """,
            countQuery = """
                    select count(e)
                    from Enrollment e
                    join e.user u
                    join e.course c
                    where (:status is null or e.status = :status)
                      and (:courseId is null or c.id = :courseId)
                      and (
                        :search is null
                        or lower(u.nome) like lower(concat('%', :search, '%'))
                        or lower(u.email) like lower(concat('%', :search, '%'))
                      )
                    """
    )
    Page<Enrollment> findAdminEnrollments(
            @Param("status") EnrollmentStatus status,
            @Param("courseId") UUID courseId,
            @Param("search") String search,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"user", "user.participantProfile", "course", "socioEconomicQuestionnaire"})
    @Query("""
            select e
            from Enrollment e
            join e.user u
            join e.course c
            where (:status is null or e.status = :status)
              and (:courseId is null or c.id = :courseId)
              and (
                :search is null
                or lower(u.nome) like lower(concat('%', :search, '%'))
                or lower(u.email) like lower(concat('%', :search, '%'))
              )
            order by e.dataInscricao desc
            """)
    List<Enrollment> findAdminEnrollmentsForExport(
            @Param("status") EnrollmentStatus status,
            @Param("courseId") UUID courseId,
            @Param("search") String search
    );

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
