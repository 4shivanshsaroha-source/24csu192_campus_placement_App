package com.careerconnect.dto.response;

import com.careerconnect.domain.entity.Application;
import com.careerconnect.domain.enums.ApplicationStatus;

import java.time.Instant;

public class ApplicationResponse {
    private String id;
    private String studentId;
    private String driveId;
    private ApplicationStatus status;
    private Instant submittedAt;

    public static ApplicationResponse from(Application application) {
        ApplicationResponse r = new ApplicationResponse();
        r.id = application.getId();
        r.studentId = application.getStudentId();
        r.driveId = application.getDriveId();
        r.status = application.getStatus();
        r.submittedAt = application.getSubmittedAt();
        return r;
    }

    public String getId() { return id; }
    public String getStudentId() { return studentId; }
    public String getDriveId() { return driveId; }
    public ApplicationStatus getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
}
