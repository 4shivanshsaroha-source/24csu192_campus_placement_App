package com.careerconnect.controller;

import com.careerconnect.domain.valueobject.EligibilityResult;
import com.careerconnect.dto.request.CreateDriveRequest;
import com.careerconnect.dto.response.DriveResponse;
import com.careerconnect.dto.response.EligibilityResponse;
import com.careerconnect.service.ApplicationService;
import com.careerconnect.service.DriveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/drives")
public class DriveController {

    private final DriveService driveService;
    private final ApplicationService applicationService;

    public DriveController(DriveService driveService, ApplicationService applicationService) {
        this.driveService = driveService;
        this.applicationService = applicationService;
    }

    /**
     * POST /api/drives  → 201 / 400 / 404 (company not found)
     */
    @PostMapping
    public ResponseEntity<DriveResponse> createDrive(
            @Valid @RequestBody CreateDriveRequest request) {
        var drive = driveService.createDrive(
                request.getCompanyId(), request.getRole(), request.getLocation(),
                request.getPackageAmount(), request.getDeadline(),
                request.getRequiredSkills(), request.getMinCgpa(),
                request.getMaxBacklogs(), request.getAllowedProgrammes(),
                request.getMinGraduationYear());
        return ResponseEntity.status(HttpStatus.CREATED).body(DriveResponse.from(drive));
    }

    /**
     * GET /api/drives  → 200
     * Optional query params: companyId, role, status, location
     */
    @GetMapping
    public ResponseEntity<List<DriveResponse>> listDrives(
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location) {
        List<DriveResponse> drives = driveService
                .listDrives(companyId, role, status, location)
                .stream()
                .map(DriveResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(drives);
    }

    /**
     * GET /api/drives/{driveId}  → 200 / 404
     */
    @GetMapping("/{driveId}")
    public ResponseEntity<DriveResponse> getDrive(@PathVariable String driveId) {
        return ResponseEntity.ok(DriveResponse.from(driveService.getDrive(driveId)));
    }

    /**
     * GET /api/drives/{driveId}/eligibility/{studentId}  → 200 / 404
     */
    @GetMapping("/{driveId}/eligibility/{studentId}")
    public ResponseEntity<EligibilityResponse> checkEligibility(
            @PathVariable String driveId,
            @PathVariable String studentId) {
        EligibilityResult result = applicationService.checkEligibility(studentId, driveId);
        EligibilityResponse response = EligibilityResponse.of(
                studentId, driveId, result.isEligible(), result.getReasons());
        return ResponseEntity.ok(response);
    }
}
