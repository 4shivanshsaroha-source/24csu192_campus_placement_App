package com.careerconnect.exception;

import com.careerconnect.domain.enums.ApplicationStatus;

public class InvalidStateTransitionException extends RuntimeException {
    public InvalidStateTransitionException(ApplicationStatus from, ApplicationStatus to) {
        super("Invalid application status transition: " + from + " → " + to);
    }
}
