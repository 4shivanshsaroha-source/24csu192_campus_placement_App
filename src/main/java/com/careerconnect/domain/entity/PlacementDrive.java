package com.careerconnect.domain.entity;

import com.careerconnect.domain.enums.DriveStatus;

import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a placement drive posted by a company.
 * Eligibility criteria embedded directly on the entity as per assignment spec.
 * Deadline invariant: deadline must not precede today on creation.
 */
public class PlacementDrive {

    private final String id;
    private final String companyId;
    private final LocalDate createdAt;

    private String role;
    private String location;
    private double packageAmount;   // in LPA
    private LocalDate deadline;
    private Set<String> requiredSkills;
    private DriveStatus status;

    // Eligibility criteria
    private double minCgpa;
    private int maxBacklogs;
    private Set<String> allowedProgrammes;   // empty = all allowed
    private int minGraduationYear;

    public PlacementDrive(String companyId,
                          String role,
                          String location,
                          double packageAmount,
                          LocalDate deadline,
                          Set<String> requiredSkills,
                          double minCgpa,
                          int maxBacklogs,
                          Set<String> allowedProgrammes,
                          int minGraduationYear) {
        validateCompanyId(companyId);
        validateRole(role);
        validateLocation(location);
        validatePackage(packageAmount);
        validateDeadline(deadline);
        validateMinCgpa(minCgpa);
        validateMaxBacklogs(maxBacklogs);
        validateMinGraduationYear(minGraduationYear);

        this.id = UUID.randomUUID().toString();
        this.companyId = companyId;
        this.createdAt = LocalDate.now();
        this.role = role.trim();
        this.location = location.trim();
        this.packageAmount = packageAmount;
        this.deadline = deadline;
        this.requiredSkills = requiredSkills == null ? new HashSet<>() : new HashSet<>(requiredSkills);
        this.status = DriveStatus.OPEN;
        this.minCgpa = minCgpa;
        this.maxBacklogs = maxBacklogs;
        this.allowedProgrammes = allowedProgrammes == null ? new HashSet<>() : new HashSet<>(allowedProgrammes);
        this.minGraduationYear = minGraduationYear;
    }

    // ---- Controlled updates ----

    public void updateDriveDetails(String role, String location, double packageAmount,
                                   LocalDate deadline, Set<String> requiredSkills,
                                   double minCgpa, int maxBacklogs,
                                   Set<String> allowedProgrammes, int minGraduationYear) {
        validateRole(role);
        validateLocation(location);
        validatePackage(packageAmount);
        validateDeadline(deadline);
        validateMinCgpa(minCgpa);
        validateMaxBacklogs(maxBacklogs);
        validateMinGraduationYear(minGraduationYear);

        this.role = role.trim();
        this.location = location.trim();
        this.packageAmount = packageAmount;
        this.deadline = deadline;
        this.requiredSkills = requiredSkills == null ? new HashSet<>() : new HashSet<>(requiredSkills);
        this.minCgpa = minCgpa;
        this.maxBacklogs = maxBacklogs;
        this.allowedProgrammes = allowedProgrammes == null ? new HashSet<>() : new HashSet<>(allowedProgrammes);
        this.minGraduationYear = minGraduationYear;
    }

    public void close() {
        this.status = DriveStatus.CLOSED;
    }

    // ---- Validation ----

    private static void validateCompanyId(String companyId) {
        if (companyId == null || companyId.isBlank()) {
            throw new IllegalArgumentException("Drive companyId must not be blank");
        }
    }

    private static void validateRole(String role) {
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Drive role must not be blank");
        }
    }

    private static void validateLocation(String location) {
        if (location == null || location.isBlank()) {
            throw new IllegalArgumentException("Drive location must not be blank");
        }
    }

    private static void validatePackage(double pkg) {
        if (pkg < 0) {
            throw new IllegalArgumentException("Package amount must not be negative, got: " + pkg);
        }
    }

    private static void validateDeadline(LocalDate deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException("Drive deadline must not be null");
        }
        if (deadline.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Drive deadline cannot precede today: " + deadline);
        }
    }

    private static void validateMinCgpa(double minCgpa) {
        if (minCgpa < 0.0 || minCgpa > 10.0) {
            throw new IllegalArgumentException("minCgpa must be between 0.0 and 10.0, got: " + minCgpa);
        }
    }

    private static void validateMaxBacklogs(int maxBacklogs) {
        if (maxBacklogs < 0) {
            throw new IllegalArgumentException("maxBacklogs must not be negative, got: " + maxBacklogs);
        }
    }

    private static void validateMinGraduationYear(int year) {
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("minGraduationYear must be between 2000 and 2100, got: " + year);
        }
    }

    // ---- Getters ----

    public String getId() { return id; }
    public String getCompanyId() { return companyId; }
    public LocalDate getCreatedAt() { return createdAt; }
    public String getRole() { return role; }
    public String getLocation() { return location; }
    public double getPackageAmount() { return packageAmount; }
    public LocalDate getDeadline() { return deadline; }
    public Set<String> getRequiredSkills() { return Collections.unmodifiableSet(requiredSkills); }
    public DriveStatus getStatus() { return status; }
    public double getMinCgpa() { return minCgpa; }
    public int getMaxBacklogs() { return maxBacklogs; }
    public Set<String> getAllowedProgrammes() { return Collections.unmodifiableSet(allowedProgrammes); }
    public int getMinGraduationYear() { return minGraduationYear; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PlacementDrive)) return false;
        return Objects.equals(id, ((PlacementDrive) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "PlacementDrive{id='" + id + "', role='" + role + "', companyId='" + companyId + "'}";
    }
}
