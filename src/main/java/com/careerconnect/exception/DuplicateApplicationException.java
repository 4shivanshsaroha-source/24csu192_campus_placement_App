package com.careerconnect.exception;

public class DuplicateApplicationException extends RuntimeException {
    public DuplicateApplicationException(String studentId, String driveId) {
        super("Student '" + studentId + "' has already applied to drive '" + driveId + "'");
    }
}
