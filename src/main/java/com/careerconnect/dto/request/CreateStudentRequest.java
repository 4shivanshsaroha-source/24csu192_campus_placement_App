package com.careerconnect.dto.request;

import jakarta.validation.constraints.*;

import java.util.Set;

public class CreateStudentRequest {

    @NotBlank(message = "name is required")
    private String name;

    @NotBlank(message = "email is required")
    @Email(message = "email must be a valid email address")
    private String email;

    @NotBlank(message = "programme is required")
    private String programme;

    @Min(value = 2000, message = "graduationYear must be >= 2000")
    @Max(value = 2100, message = "graduationYear must be <= 2100")
    private int graduationYear;

    @DecimalMin(value = "0.0", message = "cgpa must be >= 0.0")
    @DecimalMax(value = "10.0", message = "cgpa must be <= 10.0")
    private double cgpa;

    @Min(value = 0, message = "activeBacklogs must be >= 0")
    private int activeBacklogs;

    private Set<String> skills;

    // Getters & Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getProgramme() { return programme; }
    public void setProgramme(String programme) { this.programme = programme; }
    public int getGraduationYear() { return graduationYear; }
    public void setGraduationYear(int graduationYear) { this.graduationYear = graduationYear; }
    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }
    public int getActiveBacklogs() { return activeBacklogs; }
    public void setActiveBacklogs(int activeBacklogs) { this.activeBacklogs = activeBacklogs; }
    public Set<String> getSkills() { return skills; }
    public void setSkills(Set<String> skills) { this.skills = skills; }
}
