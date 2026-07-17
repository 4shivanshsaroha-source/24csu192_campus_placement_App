package com.careerconnect.service;

import com.careerconnect.domain.entity.Application;
import com.careerconnect.domain.entity.PlacementDrive;
import com.careerconnect.domain.entity.Student;
import com.careerconnect.domain.enums.ApplicationStatus;
import com.careerconnect.domain.valueobject.EligibilityResult;
import com.careerconnect.exception.DuplicateApplicationException;
import com.careerconnect.exception.IneligibleStudentException;
import com.careerconnect.exception.InvalidStateTransitionException;
import com.careerconnect.exception.ResourceNotFoundException;
import com.careerconnect.policy.EligibilityPolicy;
import com.careerconnect.repository.ApplicationRepository;
import com.careerconnect.repository.DriveRepository;
import com.careerconnect.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final StudentRepository studentRepository;
    private final DriveRepository driveRepository;
    private final EligibilityPolicy eligibilityPolicy;

    public ApplicationService(ApplicationRepository applicationRepository,
                              StudentRepository studentRepository,
                              DriveRepository driveRepository,
                              EligibilityPolicy eligibilityPolicy) {
        this.applicationRepository = applicationRepository;
        this.studentRepository = studentRepository;
        this.driveRepository = driveRepository;
        this.eligibilityPolicy = eligibilityPolicy;
    }

    /**
     * Submit a new application.
     * Invariants enforced:
     *  - student must exist
     *  - drive must exist
     *  - drive deadline must not have passed
     *  - student must be eligible per EligibilityPolicy
     *  - no duplicate application (student × drive)
     */
    public Application submitApplication(String studentId, String driveId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));

        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", driveId));

        if (drive.getDeadline().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Drive '" + driveId + "' deadline has passed: " + drive.getDeadline());
        }

        EligibilityResult result = eligibilityPolicy.evaluate(student, drive);
        if (!result.isEligible()) {
            throw new IneligibleStudentException(
                    "Student is not eligible for this drive. Reasons: " + result.getReasons());
        }

        if (applicationRepository.existsByStudentIdAndDriveId(studentId, driveId)) {
            throw new DuplicateApplicationException(studentId, driveId);
        }

        Application application = new Application(studentId, driveId);
        return applicationRepository.save(application);
    }

    /**
     * Transition an application's status.
     * Allowed transitions (from assignment spec):
     *   SUBMITTED     → UNDER_REVIEW, REJECTED, WITHDRAWN
     *   UNDER_REVIEW  → SHORTLISTED, REJECTED, WITHDRAWN
     *   SHORTLISTED   → SELECTED, REJECTED, WITHDRAWN
     *   SELECTED/REJECTED/WITHDRAWN → (terminal, no further transitions)
     */
    public Application updateStatus(String applicationId, ApplicationStatus newStatus) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));

        ApplicationStatus current = application.getStatus();
        if (!isAllowedTransition(current, newStatus)) {
            throw new InvalidStateTransitionException(current, newStatus);
        }

        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    public Application getApplication(String applicationId) {
        return applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ResourceNotFoundException("Application", applicationId));
    }

    public List<Application> getApplicationsForStudent(String studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student", studentId);
        }
        return applicationRepository.findByStudentId(studentId);
    }

    public EligibilityResult checkEligibility(String studentId, String driveId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student", studentId));
        PlacementDrive drive = driveRepository.findById(driveId)
                .orElseThrow(() -> new ResourceNotFoundException("PlacementDrive", driveId));
        return eligibilityPolicy.evaluate(student, drive);
    }

    // ---- Transition table ----

    private static boolean isAllowedTransition(ApplicationStatus from, ApplicationStatus to) {
        return switch (from) {
            case SUBMITTED    -> Set.of(ApplicationStatus.UNDER_REVIEW,
                                        ApplicationStatus.REJECTED,
                                        ApplicationStatus.WITHDRAWN).contains(to);
            case UNDER_REVIEW -> Set.of(ApplicationStatus.SHORTLISTED,
                                        ApplicationStatus.REJECTED,
                                        ApplicationStatus.WITHDRAWN).contains(to);
            case SHORTLISTED  -> Set.of(ApplicationStatus.SELECTED,
                                        ApplicationStatus.REJECTED,
                                        ApplicationStatus.WITHDRAWN).contains(to);
            // SELECTED, REJECTED, WITHDRAWN are terminal
            default           -> false;
        };
    }
}
