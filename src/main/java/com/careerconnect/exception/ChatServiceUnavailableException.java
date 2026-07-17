package com.careerconnect.exception;

public class ChatServiceUnavailableException extends RuntimeException {
    public ChatServiceUnavailableException(String message) {
        super(message);
    }
    public ChatServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
