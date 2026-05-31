package com.aimock.interview.common.exception;

/** Thrown for semantically invalid requests not caught by bean validation. Mapped to HTTP 400. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
