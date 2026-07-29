package com.sol.service;

import com.sol.dto.CourseRequestDTO;
import com.sol.dto.CourseResponseDTO;
import com.sol.entity.Course;
import com.sol.exception.BusinessException;
import com.sol.exception.ConflictException;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.CourseRepository;
import com.sol.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public Page<CourseResponseDTO> findAll(String titulo, Pageable pageable) {
        Page<Course> courses = titulo == null || titulo.isBlank()
                ? courseRepository.findAll(pageable)
                : courseRepository.findByTituloContainingIgnoreCase(titulo.trim(), pageable);

        return courses
                .map(this::toResponse);
    }

    public CourseResponseDTO findById(UUID id) {
        Course course = findEntityById(id);
        return toResponse(course);
    }

    @Transactional
    public CourseResponseDTO create(CourseRequestDTO request) {
        validateCourseDates(request);

        Course course = new Course();
        applyRequest(course, request);

        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponseDTO update(UUID id, CourseRequestDTO request) {
        validateCourseDates(request);

        Course course = findEntityById(id);
        applyRequest(course, request);

        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public void delete(UUID id) {
        Course course = findEntityById(id);

        if (enrollmentRepository.existsByCourseId(id)) {
            throw new ConflictException("Course cannot be deleted because it already has enrollments");
        }

        courseRepository.delete(course);
    }

    public Course findEntityById(UUID id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }

    private void applyRequest(Course course, CourseRequestDTO request) {
        course.setTitulo(request.titulo());
        course.setDescricao(request.descricao());
        course.setImagemUrl(request.imagemUrl());
        course.setDataInicio(request.dataInicio());
        course.setDataFim(request.dataFim());
        course.setVagas(request.vagas());
    }

    private void validateCourseDates(CourseRequestDTO request) {
        if (request.dataFim().isBefore(request.dataInicio())) {
            throw new BusinessException("Course end date must be greater than or equal to start date");
        }
    }

    public CourseResponseDTO toResponse(Course course) {
        return new CourseResponseDTO(
                course.getId(),
                course.getTitulo(),
                course.getDescricao(),
                course.getImagemUrl(),
                course.getDataInicio(),
                course.getDataFim(),
                course.getVagas(),
                course.getCreatedAt(),
                course.getUpdatedAt()
        );
    }
}
