package com.careerconnect.domain.entity;

import com.careerconnect.domain.enums.ApplicationStatus;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Represents a student's application to a placement drive.
 * Status transitions are enforced by ApplicationService — this entity
 * exposes only a raw setStatus that services call after validating transitions.
 */
public class Application {

    private final String id;
    private final String studentId;
    private final String driveId;
    private final Instant submittedAt;
    private ApplicationStatus status;

    public Application(String studentId, String driveId) {
        validateStudentId(studentId);
        validateDriveId(driveId);

        this.id = UUID.randomUUID().toString();
        this.studentId = studentId;
        this.driveId = driveId;
        this.submittedAt = Instant.now();
        this.status = ApplicationStatus.SUBMITTED;
    }

    /**
     * Package-private status setter — called only by ApplicationService
     * after transition validation.
     */
    public void setStatus(ApplicationStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("Application status must not be null");
        }
        this.status = newStatus;
    }

    // ---- Validation ----

    private static void validateStudentId(String studentId) {
        if (studentId == null || studentId.isBlank()) {
            throw new IllegalArgumentException("Application studentId must not be blank");
        }
    }

    private static void validateDriveId(String driveId) {
        if (driveId == null || driveId.isBlank()) {
            throw new IllegalArgumentException("Application driveId must not be blank");
        }
    }

    // ---- Getters ----

    public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getDriveId() { return driveId; }
    public Instant getSubmittedAt() { return submittedAt; }
    public ApplicationStatus getStatus() { return status; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Application)) return false;
        return Objects.equals(id, ((Application) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Application{id='" + id + "', studentId='" + studentId
                + "', driveId='" + driveId + "', status=" + status + '}';
    }
}
