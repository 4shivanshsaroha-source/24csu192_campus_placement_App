package com.careerconnect.controller;

import com.careerconnect.dto.request.UpdateApplicationStatusRequest;
import com.careerconnect.dto.response.ApplicationResponse;
import com.careerconnect.service.ApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
public class ApplicationController {

    private final ApplicationService applicationService;

    public ApplicationController(ApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    /**
     * POST /api/drives/{driveId}/applications  → 201 / 400 / 404 / 409
     */
    @PostMapping("/api/drives/{driveId}/applications")
    public ResponseEntity<ApplicationResponse> submitApplication(
            @PathVariable String driveId,
            @RequestParam String studentId) {
        var application = applicationService.submitApplication(studentId, driveId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApplicationResponse.from(application));
    }

    /**
     * GET /api/students/{studentId}/applications  → 200 / 404
     */
    @GetMapping("/api/students/{studentId}/applications")
    public ResponseEntity<List<ApplicationResponse>> getApplicationsForStudent(
            @PathVariable String studentId) {
        List<ApplicationResponse> apps = applicationService
                .getApplicationsForStudent(studentId)
                .stream()
                .map(ApplicationResponse::from)
                .collect(Collectors.toList());
        return ResponseEntity.ok(apps);
    }

    /**
     * GET /api/applications/{applicationId}  → 200 / 404
     */
    @GetMapping("/api/applications/{applicationId}")
    public ResponseEntity<ApplicationResponse> getApplication(
            @PathVariable String applicationId) {
        return ResponseEntity.ok(
                ApplicationResponse.from(applicationService.getApplication(applicationId)));
    }

    /**
     * PATCH /api/applications/{applicationId}/status  → 200 / 400 / 404 / 409
     */
    @PatchMapping("/api/applications/{applicationId}/status")
    public ResponseEntity<ApplicationResponse> updateStatus(
            @PathVariable String applicationId,
            @Valid @RequestBody UpdateApplicationStatusRequest request) {
        var application = applicationService.updateStatus(applicationId, request.getStatus());
        return ResponseEntity.ok(ApplicationResponse.from(application));
    }
}
