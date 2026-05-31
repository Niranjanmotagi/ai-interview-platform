package com.aimock.interview.common.exception;

/** Raised when the AI provider call fails or returns an unusable response. Mapped to HTTP 502. */
public class AiException extends RuntimeException {

    public AiException(String message) {
        super(message);
    }

    public AiException(String message, Throwable cause) {
        super(message, cause);
    }
}
