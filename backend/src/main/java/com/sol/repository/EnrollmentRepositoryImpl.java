package com.sol.repository;

import com.sol.entity.Course;
import com.sol.entity.Enrollment;
import com.sol.entity.EnrollmentStatus;
import com.sol.entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Order;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class EnrollmentRepositoryImpl implements EnrollmentRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Enrollment> findAdminEnrollments(
            EnrollmentStatus status,
            UUID courseId,
            String search,
            Pageable pageable
    ) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Enrollment> query = builder.createQuery(Enrollment.class);
        Root<Enrollment> enrollment = query.from(Enrollment.class);
        enrollment.fetch("user", JoinType.INNER).fetch("participantProfile", JoinType.LEFT);
        enrollment.fetch("course", JoinType.INNER);
        enrollment.fetch("socioEconomicQuestionnaire", JoinType.LEFT);

        Join<Enrollment, User> user = enrollment.join("user", JoinType.INNER);
        Join<Enrollment, Course> course = enrollment.join("course", JoinType.INNER);

        query.select(enrollment)
                .where(buildPredicates(builder, enrollment, user, course, status, courseId, search))
                .orderBy(buildOrders(builder, enrollment, pageable.getSort()));

        TypedQuery<Enrollment> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        long total = countAdminEnrollments(status, courseId, search);
        return new PageImpl<>(typedQuery.getResultList(), pageable, total);
    }

    @Override
    public List<Enrollment> findAdminEnrollmentsForExport(
            EnrollmentStatus status,
            UUID courseId,
            String search
    ) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Enrollment> query = builder.createQuery(Enrollment.class);
        Root<Enrollment> enrollment = query.from(Enrollment.class);
        enrollment.fetch("user", JoinType.INNER).fetch("participantProfile", JoinType.LEFT);
        enrollment.fetch("course", JoinType.INNER);
        enrollment.fetch("socioEconomicQuestionnaire", JoinType.LEFT);

        Join<Enrollment, User> user = enrollment.join("user", JoinType.INNER);
        Join<Enrollment, Course> course = enrollment.join("course", JoinType.INNER);

        query.select(enrollment)
                .where(buildPredicates(builder, enrollment, user, course, status, courseId, search))
                .orderBy(builder.desc(enrollment.get("dataInscricao")));

        return entityManager.createQuery(query).getResultList();
    }

    private long countAdminEnrollments(EnrollmentStatus status, UUID courseId, String search) {
        CriteriaBuilder builder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Long> query = builder.createQuery(Long.class);
        Root<Enrollment> enrollment = query.from(Enrollment.class);
        Join<Enrollment, User> user = enrollment.join("user", JoinType.INNER);
        Join<Enrollment, Course> course = enrollment.join("course", JoinType.INNER);

        query.select(builder.count(enrollment))
                .where(buildPredicates(builder, enrollment, user, course, status, courseId, search));

        return entityManager.createQuery(query).getSingleResult();
    }

    private Predicate[] buildPredicates(
            CriteriaBuilder builder,
            Root<Enrollment> enrollment,
            Join<Enrollment, User> user,
            Join<Enrollment, Course> course,
            EnrollmentStatus status,
            UUID courseId,
            String search
    ) {
        List<Predicate> predicates = new ArrayList<>();

        if (status != null) {
            predicates.add(builder.equal(enrollment.get("status"), status));
        }

        if (courseId != null) {
            predicates.add(builder.equal(course.get("id"), courseId));
        }

        if (search != null && !search.isBlank()) {
            String searchPattern = "%" + search.toLowerCase() + "%";
            predicates.add(builder.or(
                    builder.like(builder.lower(user.get("nome")), searchPattern),
                    builder.like(builder.lower(user.get("email")), searchPattern)
            ));
        }

        return predicates.toArray(Predicate[]::new);
    }

    private List<Order> buildOrders(CriteriaBuilder builder, Root<Enrollment> enrollment, Sort sort) {
        if (sort.isUnsorted()) {
            return List.of(builder.desc(enrollment.get("dataInscricao")));
        }

        return sort.stream()
                .map(order -> order.isAscending()
                        ? builder.asc(enrollment.get(order.getProperty()))
                        : builder.desc(enrollment.get(order.getProperty())))
                .toList();
    }
}
