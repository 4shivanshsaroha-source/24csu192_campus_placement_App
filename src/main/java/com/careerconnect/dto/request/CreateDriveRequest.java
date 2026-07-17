package com.careerconnect.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.util.Set;

public class CreateDriveRequest {

    @NotBlank(message = "companyId is required")
    private String companyId;

    @NotBlank(message = "role is required")
    private String role;

    @NotBlank(message = "location is required")
    private String location;

    @DecimalMin(value = "0.0", message = "packageAmount must be >= 0")
    private double packageAmount;

    @NotNull(message = "deadline is required")
    @Future(message = "deadline must be a future date")
    private LocalDate deadline;

    private Set<String> requiredSkills;

    @DecimalMin(value = "0.0", message = "minCgpa must be >= 0.0")
    @DecimalMax(value = "10.0", message = "minCgpa must be <= 10.0")
    private double minCgpa;

    @Min(value = 0, message = "maxBacklogs must be >= 0")
    private int maxBacklogs;

    private Set<String> allowedProgrammes;

    @Min(value = 2000, message = "minGraduationYear must be >= 2000")
    @Max(value = 2100, message = "minGraduationYear must be <= 2100")
    private int minGraduationYear;

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public double getPackageAmount() { return packageAmount; }
    public void setPackageAmount(double packageAmount) { this.packageAmount = packageAmount; }
    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }
    public Set<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(Set<String> requiredSkills) { this.requiredSkills = requiredSkills; }
    public double getMinCgpa() { return minCgpa; }
    public void setMinCgpa(double minCgpa) { this.minCgpa = minCgpa; }
    public int getMaxBacklogs() { return maxBacklogs; }
    public void setMaxBacklogs(int maxBacklogs) { this.maxBacklogs = maxBacklogs; }
    public Set<String> getAllowedProgrammes() { return allowedProgrammes; }
    public void setAllowedProgrammes(Set<String> allowedProgrammes) { this.allowedProgrammes = allowedProgrammes; }
    public int getMinGraduationYear() { return minGraduationYear; }
    public void setMinGraduationYear(int minGraduationYear) { this.minGraduationYear = minGraduationYear; }
}
