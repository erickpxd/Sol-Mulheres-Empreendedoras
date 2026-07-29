package com.sol.service;

import com.sol.TestFixtures;
import com.sol.entity.Course;
import com.sol.entity.Enrollment;
import com.sol.entity.EnrollmentStatus;
import com.sol.entity.Role;
import com.sol.entity.User;
import com.sol.exception.BusinessException;
import com.sol.exception.ConflictException;
import com.sol.exception.ResourceNotFoundException;
import com.sol.repository.EnrollmentRepository;
import com.sol.repository.ParticipantProfileRepository;
import com.sol.repository.SocioEconomicQuestionnaireRepository;
import com.sol.security.AuthenticatedUserService;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private SocioEconomicQuestionnaireRepository questionnaireRepository;

    @Mock
    private ParticipantProfileRepository participantProfileRepository;

    @Mock
    private AuthenticatedUserService authenticatedUserService;

    @Mock
    private CourseService courseService;

    @InjectMocks
    private EnrollmentService enrollmentService;

    @Test
    void createsEnrollmentWithPendingQuestionnaireStatus() {
        UUID courseId = UUID.randomUUID();
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        Course course = TestFixtures.course(courseId);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(courseService.findEntityById(courseId)).thenReturn(course);
        when(enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId)).thenReturn(false);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> {
            Enrollment enrollment = invocation.getArgument(0);
            enrollment.setId(UUID.randomUUID());
            return enrollment;
        });

        var response = enrollmentService.enrollCurrentUser(courseId);

        assertThat(response.userId()).isEqualTo(user.getId());
        assertThat(response.courseId()).isEqualTo(courseId);
        assertThat(response.status()).isEqualTo(EnrollmentStatus.PENDING_QUESTIONNAIRE);
    }

    @Test
    void blocksDuplicatedEnrollmentForSameCourse() {
        UUID courseId = UUID.randomUUID();
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        Course course = TestFixtures.course(courseId);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(courseService.findEntityById(courseId)).thenReturn(course);
        when(enrollmentRepository.existsByUserIdAndCourseId(user.getId(), courseId)).thenReturn(true);

        assertThatThrownBy(() -> enrollmentService.enrollCurrentUser(courseId))
                .isInstanceOf(ConflictException.class)
                .hasMessage("User is already enrolled in this course");
    }

    @Test
    void requiresParticipantProfileBeforeQuestionnaire() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        Course course = TestFixtures.course(UUID.randomUUID());
        Enrollment enrollment = TestFixtures.enrollment(UUID.randomUUID(), user, course, EnrollmentStatus.PENDING_QUESTIONNAIRE);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(enrollmentRepository.findByIdAndUserId(enrollment.getId(), user.getId())).thenReturn(Optional.of(enrollment));
        when(participantProfileRepository.findByUserId(user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.answerQuestionnaire(
                enrollment.getId(),
                TestFixtures.questionnaireRequest()))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Participant profile is required before answering the socio-economic questionnaire");
    }

    @Test
    void completesEnrollmentAfterQuestionnaire() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        Course course = TestFixtures.course(UUID.randomUUID());
        var profile = TestFixtures.participantProfile(UUID.randomUUID(), user);
        Enrollment enrollment = TestFixtures.enrollment(UUID.randomUUID(), user, course, EnrollmentStatus.PENDING_QUESTIONNAIRE);
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(enrollmentRepository.findByIdAndUserId(enrollment.getId(), user.getId())).thenReturn(Optional.of(enrollment));
        when(participantProfileRepository.findByUserId(user.getId())).thenReturn(Optional.of(profile));
        when(questionnaireRepository.existsByEnrollmentId(enrollment.getId())).thenReturn(false);
        when(enrollmentRepository.save(enrollment)).thenReturn(enrollment);

        var response = enrollmentService.answerQuestionnaire(
                enrollment.getId(),
                TestFixtures.questionnaireRequest());

        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.COMPLETED);
        assertThat(enrollment.getSocioEconomicQuestionnaire()).isNotNull();
        assertThat(response.status()).isEqualTo(EnrollmentStatus.COMPLETED);
        assertThat(response.socioEconomicQuestionnaire()).isNotNull();
    }

    @Test
    void blocksAccessToEnrollmentFromAnotherUser() {
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        UUID enrollmentId = UUID.randomUUID();
        when(authenticatedUserService.getCurrentUser()).thenReturn(user);
        when(enrollmentRepository.findByIdAndUserId(enrollmentId, user.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> enrollmentService.answerQuestionnaire(
                enrollmentId,
                TestFixtures.questionnaireRequest()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Enrollment not found for current user");
    }

    @Test
    void generatesValidExcelWorkbook() throws Exception {
        UUID courseId = UUID.randomUUID();
        User user = TestFixtures.user(UUID.randomUUID(), "maria@example.com", Role.CLIENT);
        Course course = TestFixtures.course(courseId);
        TestFixtures.participantProfile(UUID.randomUUID(), user);
        Enrollment enrollment = TestFixtures.enrollment(UUID.randomUUID(), user, course, EnrollmentStatus.COMPLETED);
        TestFixtures.questionnaire(UUID.randomUUID(), enrollment);
        when(courseService.findEntityById(courseId)).thenReturn(course);
        when(enrollmentRepository.findAdminEnrollmentsForExport(EnrollmentStatus.COMPLETED, courseId, "Maria"))
                .thenReturn(List.of(enrollment));

        byte[] file = enrollmentService.exportAdminEnrollments(courseId, EnrollmentStatus.COMPLETED, " Maria ");

        assertThat(file).isNotEmpty();
        try (var workbook = WorkbookFactory.create(new ByteArrayInputStream(file))) {
            var sheet = workbook.getSheet("inscricoes");
            assertThat(sheet).isNotNull();
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("Nome da usuaria");
            assertThat(sheet.getRow(1).getCell(0).getStringCellValue()).isEqualTo("Maria Silva");
            assertThat(sheet.getRow(1).getCell(6).getStringCellValue()).isEqualTo("Marketing Digital");
            assertThat(sheet.getRow(1).getCell(7).getStringCellValue()).isEqualTo("COMPLETED");
        }

        verify(enrollmentRepository).findAdminEnrollmentsForExport(EnrollmentStatus.COMPLETED, courseId, "Maria");
    }
}
