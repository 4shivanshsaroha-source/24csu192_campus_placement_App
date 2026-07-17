package com.careerconnect.domain.entity;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a student registered in the placement system.
 * All fields use private access; updates go through controlled methods
 * so invariants (non-null, non-negative CGPA, etc.) are always enforced.
 */
public class Student {

    private final String id;
    private String name;
    private String email;       // unique enforced at repository/service level
    private String programme;
    private int graduationYear;
    private double cgpa;
    private int activeBacklogs;
    private Set<String> skills;

    public Student(String name,
                   String email,
                   String programme,
                   int graduationYear,
                   double cgpa,
                   int activeBacklogs,
                   Set<String> skills) {
        validateName(name);
        validateEmail(email);
        validateProgramme(programme);
        validateGraduationYear(graduationYear);
        validateCgpa(cgpa);
        validateActiveBacklogs(activeBacklogs);

        this.id = UUID.randomUUID().toString();
        this.name = name.trim();
        this.email = email.trim().toLowerCase();
        this.programme = programme.trim();
        this.graduationYear = graduationYear;
        this.cgpa = cgpa;
        this.activeBacklogs = activeBacklogs;
        this.skills = skills == null ? new HashSet<>() : new HashSet<>(skills);
    }

    // ---- Controlled update methods ----

    public void updateProfile(String name, String programme, int graduationYear,
                              double cgpa, int activeBacklogs, Set<String> skills) {
        validateName(name);
        validateProgramme(programme);
        validateGraduationYear(graduationYear);
        validateCgpa(cgpa);
        validateActiveBacklogs(activeBacklogs);

        this.name = name.trim();
        this.programme = programme.trim();
        this.graduationYear = graduationYear;
        this.cgpa = cgpa;
        this.activeBacklogs = activeBacklogs;
        this.skills = skills == null ? new HashSet<>() : new HashSet<>(skills);
    }

    // ---- Validation helpers ----

    private static void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
    }

    private static void validateEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Student email must not be blank");
        }
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Student email is not valid: " + email);
        }
    }

    private static void validateProgramme(String programme) {
        if (programme == null || programme.isBlank()) {
            throw new IllegalArgumentException("Student programme must not be blank");
        }
    }

    private static void validateGraduationYear(int year) {
        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Graduation year must be between 2000 and 2100, got: " + year);
        }
    }

    private static void validateCgpa(double cgpa) {
        if (cgpa < 0.0 || cgpa > 10.0) {
            throw new IllegalArgumentException("CGPA must be between 0.0 and 10.0, got: " + cgpa);
        }
    }

    private static void validateActiveBacklogs(int backlogs) {
        if (backlogs < 0) {
            throw new IllegalArgumentException("Active backlogs must not be negative, got: " + backlogs);
        }
    }

    // ---- Getters ----

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getProgramme() { return programme; }
    public int getGraduationYear() { return graduationYear; }
    public double getCgpa() { return cgpa; }
    public int getActiveBacklogs() { return activeBacklogs; }
    public Set<String> getSkills() { return Collections.unmodifiableSet(skills); }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        return Objects.equals(id, ((Student) o).id);
    }

    @Override
    public int hashCode() { return Objects.hash(id); }

    @Override
    public String toString() {
        return "Student{id='" + id + "', name='" + name + "', email='" + email + "'}";
    }
}
