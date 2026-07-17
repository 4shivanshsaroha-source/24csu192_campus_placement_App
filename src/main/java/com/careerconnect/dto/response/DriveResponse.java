package com.careerconnect.dto.response;

import com.careerconnect.domain.entity.PlacementDrive;
import com.careerconnect.domain.enums.DriveStatus;

import java.time.LocalDate;
import java.util.Set;

public class DriveResponse {
    private String id;
    private String companyId;
    private String role;
    private String location;
    private double packageAmount;
    private LocalDate deadline;
    private LocalDate createdAt;
    private Set<String> requiredSkills;
    private DriveStatus status;
    private double minCgpa;
    private int maxBacklogs;
    private Set<String> allowedProgrammes;
    private int minGraduationYear;

    public static DriveResponse from(PlacementDrive drive) {
        DriveResponse r = new DriveResponse();
        r.id = drive.getId();
        r.companyId = drive.getCompanyId();
        r.role = drive.getRole();
        r.location = drive.getLocation();
        r.packageAmount = drive.getPackageAmount();
        r.deadline = drive.getDeadline();
        r.createdAt = drive.getCreatedAt();
        r.requiredSkills = drive.getRequiredSkills();
        r.status = drive.getStatus();
        r.minCgpa = drive.getMinCgpa();
        r.maxBacklogs = drive.getMaxBacklogs();
        r.allowedProgrammes = drive.getAllowedProgrammes();
        r.minGraduationYear = drive.getMinGraduationYear();
        return r;
    }

    public String getId() { return id; }
    public String getCompanyId() { return companyId; }
    public String getRole() { return role; }
    public String getLocation() { return location; }
    public double getPackageAmount() { return packageAmount; }
    public LocalDate getDeadline() { return deadline; }
    public LocalDate getCreatedAt() { return createdAt; }
    public Set<String> getRequiredSkills() { return requiredSkills; }
    public DriveStatus getStatus() { return status; }
    public double getMinCgpa() { return minCgpa; }
    public int getMaxBacklogs() { return maxBacklogs; }
    public Set<String> getAllowedProgrammes() { return allowedProgrammes; }
    public int getMinGraduationYear() { return minGraduationYear; }
}
