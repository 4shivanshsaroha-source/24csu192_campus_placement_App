package com.careerconnect;

import com.careerconnect.domain.entity.Application;
import com.careerconnect.domain.entity.Company;
import com.careerconnect.domain.entity.PlacementDrive;
import com.careerconnect.domain.entity.Student;
import com.careerconnect.domain.enums.ApplicationStatus;
import com.careerconnect.exception.DuplicateApplicationException;
import com.careerconnect.exception.IneligibleStudentException;
import com.careerconnect.exception.InvalidStateTransitionException;
import com.careerconnect.policy.CompositeEligibilityPolicy;
import com.careerconnect.repository.impl.InMemoryApplicationRepository;
import com.careerconnect.repository.impl.InMemoryCompanyRepository;
import com.careerconnect.repository.impl.InMemoryDriveRepository;
import com.careerconnect.repository.impl.InMemoryStudentRepository;
import com.careerconnect.service.ApplicationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure JUnit 5 tests — no Spring context required.
 * Proves business logic is fully decoupled from the web layer.
 */
class BusinessLogicTest {

    private InMemoryStudentRepository studentRepo;
    private InMemoryDriveRepository driveRepo;
    private InMemoryApplicationRepository appRepo;
    private InMemoryCompanyRepository companyRepo;
    private ApplicationService applicationService;

    private Student eligibleStudent;
    private PlacementDrive drive;

    @BeforeEach
    void setUp() {
        studentRepo = new InMemoryStudentRepository();
        driveRepo = new InMemoryDriveRepository();
        appRepo = new InMemoryApplicationRepository();
        companyRepo = new InMemoryCompanyRepository();

        CompositeEligibilityPolicy policy = new CompositeEligibilityPolicy();
        applicationService = new ApplicationService(appRepo, studentRepo, driveRepo, policy);

        // Seed a company
        Company company = new Company("TechCorp", "Technology", "A tech company");
        companyRepo.save(company);

        // Eligible student: CGPA 8.5, 0 backlogs, B.Tech, 2025, has Java+Spring skills
        eligibleStudent = new Student("Alice", "alice@example.com", "B.Tech",
                2025, 8.5, 0, Set.of("Java", "Spring", "SQL"));
        studentRepo.save(eligibleStudent);

        // Drive: minCgpa 7.5, maxBacklogs 1, allowedProgrammes empty (all), minGradYear 2024
        drive = new PlacementDrive(company.getId(), "Software Engineer", "Bangalore",
                12.0, LocalDate.now().plusDays(30),
                Set.of("Java", "Spring"), 7.5, 1, Set.of(), 2024);
        driveRepo.save(drive);
    }

    @Test
    @DisplayName("T-B01: Eligible student can submit application successfully")
    void eligibleStudentCanApply() {
        Application app = applicationService.submitApplication(
                eligibleStudent.getId(), drive.getId());

        assertNotNull(app);
        assertEquals(ApplicationStatus.SUBMITTED, app.getStatus());
        assertEquals(eligibleStudent.getId(), app.getStudentId());
        assertEquals(drive.getId(), app.getDriveId());
    }

    @Test
    @DisplayName("T-B02: Ineligible student (low CGPA) is rejected with human-readable reason")
    void ineligibleStudentCgpaRejected() {
        Student lowCgpa = new Student("Bob", "bob@example.com", "B.Tech",
                2025, 6.0, 0, Set.of("Java", "Spring", "SQL"));
        studentRepo.save(lowCgpa);

        IneligibleStudentException ex = assertThrows(IneligibleStudentException.class,
                () -> applicationService.submitApplication(lowCgpa.getId(), drive.getId()));

        assertTrue(ex.getMessage().contains("7.5"),
                "Reason should mention the minimum CGPA 7.5");
        assertTrue(ex.getMessage().contains("6.0"),
                "Reason should mention the student's actual CGPA 6.0");
    }

    @Test
    @DisplayName("T-B03: Ineligible student (missing skill) is rejected with human-readable reason")
    void ineligibleStudentMissingSkillRejected() {
        Student noSpring = new Student("Carol", "carol@example.com", "B.Tech",
                2025, 8.5, 0, Set.of("Java"));   // missing Spring
        studentRepo.save(noSpring);

        IneligibleStudentException ex = assertThrows(IneligibleStudentException.class,
                () -> applicationService.submitApplication(noSpring.getId(), drive.getId()));

        assertTrue(ex.getMessage().toLowerCase().contains("spring"),
                "Reason should mention the missing skill 'Spring'");
    }

    @Test
    @DisplayName("T-B04: Duplicate application for same student × drive is rejected with 409-equivalent")
    void duplicateApplicationRejected() {
        applicationService.submitApplication(eligibleStudent.getId(), drive.getId());

        assertThrows(DuplicateApplicationException.class,
                () -> applicationService.submitApplication(
                        eligibleStudent.getId(), drive.getId()));
    }

    @Test
    @DisplayName("T-B05: Valid status transitions succeed (SUBMITTED → UNDER_REVIEW → SHORTLISTED → SELECTED)")
    void validStatusTransitions() {
        Application app = applicationService.submitApplication(
                eligibleStudent.getId(), drive.getId());

        applicationService.updateStatus(app.getId(), ApplicationStatus.UNDER_REVIEW);
        assertEquals(ApplicationStatus.UNDER_REVIEW,
                applicationService.getApplication(app.getId()).getStatus());

        applicationService.updateStatus(app.getId(), ApplicationStatus.SHORTLISTED);
        assertEquals(ApplicationStatus.SHORTLISTED,
                applicationService.getApplication(app.getId()).getStatus());

        applicationService.updateStatus(app.getId(), ApplicationStatus.SELECTED);
        assertEquals(ApplicationStatus.SELECTED,
                applicationService.getApplication(app.getId()).getStatus());
    }

    @Test
    @DisplayName("T-B06: Invalid transition SELECTED → SUBMITTED throws InvalidStateTransitionException")
    void invalidTransitionSelectedToSubmitted() {
        Application app = applicationService.submitApplication(
                eligibleStudent.getId(), drive.getId());
        applicationService.updateStatus(app.getId(), ApplicationStatus.UNDER_REVIEW);
        applicationService.updateStatus(app.getId(), ApplicationStatus.SHORTLISTED);
        applicationService.updateStatus(app.getId(), ApplicationStatus.SELECTED);

        assertThrows(InvalidStateTransitionException.class,
                () -> applicationService.updateStatus(app.getId(), ApplicationStatus.SUBMITTED));
    }

    @Test
    @DisplayName("T-B07: Invalid transition SUBMITTED → SELECTED throws InvalidStateTransitionException")
    void invalidTransitionSubmittedToSelected() {
        Application app = applicationService.submitApplication(
                eligibleStudent.getId(), drive.getId());

        assertThrows(InvalidStateTransitionException.class,
                () -> applicationService.updateStatus(app.getId(), ApplicationStatus.SELECTED));
    }

    @Test
    @DisplayName("T-B08: Student can be WITHDRAWN from UNDER_REVIEW")
    void withdrawnFromUnderReview() {
        Application app = applicationService.submitApplication(
                eligibleStudent.getId(), drive.getId());
        applicationService.updateStatus(app.getId(), ApplicationStatus.UNDER_REVIEW);
        applicationService.updateStatus(app.getId(), ApplicationStatus.WITHDRAWN);

        assertEquals(ApplicationStatus.WITHDRAWN,
                applicationService.getApplication(app.getId()).getStatus());
    }
}
