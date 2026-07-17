package com.careerconnect.dto.request;

import jakarta.validation.constraints.NotBlank;

public class ChatRequest {

    @NotBlank(message = "studentId is required")
    private String studentId;

    // Optional — needed for eligibility-explanation and preparation-guidance intents
    private String driveId;

    @NotBlank(message = "message is required")
    private String message;

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getDriveId() { return driveId; }
    public void setDriveId(String driveId) { this.driveId = driveId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
