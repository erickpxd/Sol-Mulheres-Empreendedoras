package com.sol.repository;

import com.sol.entity.Course;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {

    Page<Course> findByTituloContainingIgnoreCase(String titulo, Pageable pageable);

    java.util.List<Course> findTop6ByOrderByCreatedAtDesc();
}
