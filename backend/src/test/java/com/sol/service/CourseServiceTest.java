package com.sol.service;

import com.sol.TestFixtures;
import com.sol.entity.Course;
import com.sol.exception.BusinessException;
import com.sol.exception.ConflictException;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.CourseRepository;
import com.sol.repository.EnrollmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void listsCoursesWithAndWithoutTitleSearch() {
        var pageable = PageRequest.of(0, 10);
        Course course = TestFixtures.course(UUID.randomUUID());
        when(courseRepository.findAll(pageable)).thenReturn(new PageImpl<>(java.util.List.of(course)));
        when(courseRepository.findByTituloContainingIgnoreCase("Marketing", pageable))
                .thenReturn(new PageImpl<>(java.util.List.of(course)));

        var allCourses = courseService.findAll(null, pageable);
        var filteredCourses = courseService.findAll(" Marketing ", pageable);

        assertThat(allCourses.getContent()).hasSize(1);
        assertThat(filteredCourses.getContent()).hasSize(1);
        assertThat(filteredCourses.getContent().get(0).titulo()).isEqualTo("Marketing Digital");
    }

    @Test
    void createsValidCourse() {
        var request = TestFixtures.courseRequest(LocalDate.of(2026, 7, 1), LocalDate.of(2026, 7, 15));
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> {
            Course course = invocation.getArgument(0);
            course.setId(UUID.randomUUID());
            return course;
        });

        var response = courseService.create(request);

        assertThat(response.titulo()).isEqualTo("Marketing Digital");
        assertThat(response.dataInicio()).isEqualTo(LocalDate.of(2026, 7, 1));
        assertThat(response.dataFim()).isEqualTo(LocalDate.of(2026, 7, 15));
        assertThat(response.vagas()).isEqualTo(30);
    }

    @Test
    void updatesCourse() {
        UUID courseId = UUID.randomUUID();
        Course course = TestFixtures.course(courseId);
        var request = TestFixtures.courseRequest(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 20));
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(courseRepository.save(course)).thenReturn(course);

        var response = courseService.update(courseId, request);

        assertThat(response.id()).isEqualTo(courseId);
        assertThat(response.dataInicio()).isEqualTo(LocalDate.of(2026, 8, 1));
        assertThat(response.dataFim()).isEqualTo(LocalDate.of(2026, 8, 20));
    }

    @Test
    void validatesEndDateAfterStartDate() {
        var request = TestFixtures.courseRequest(LocalDate.of(2026, 7, 15), LocalDate.of(2026, 7, 1));

        assertThatThrownBy(() -> courseService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Course end date must be greater than or equal to start date");

        verify(courseRepository, never()).save(any());
    }

    @Test
    void blocksDeleteWhenCourseHasEnrollments() {
        UUID courseId = UUID.randomUUID();
        Course course = TestFixtures.course(courseId);
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(enrollmentRepository.existsByCourseId(courseId)).thenReturn(true);

        assertThatThrownBy(() -> courseService.delete(courseId))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Course cannot be deleted because it already has enrollments");

        verify(courseRepository, never()).delete(any());
    }

    @Test
    void deletesCourseWithoutEnrollments() {
        UUID courseId = UUID.randomUUID();
        Course course = TestFixtures.course(courseId);
        when(courseRepository.findById(courseId)).thenReturn(Optional.of(course));
        when(enrollmentRepository.existsByCourseId(courseId)).thenReturn(false);

        courseService.delete(courseId);

        verify(courseRepository).delete(course);
    }

    @Test
    void findEntityByIdFailsWhenCourseDoesNotExist() {
        UUID courseId = UUID.randomUUID();
        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.findEntityById(courseId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Course not found");
    }
}
