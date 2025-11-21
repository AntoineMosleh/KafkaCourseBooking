package com.example.coursebooking.domain.exception;

public class DomainException extends RuntimeException {
    private final ErrorCode errorCode;

    protected DomainException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public enum ErrorCode {
        COURSE_NOT_FOUND,
        COURSE_FULL,
    }
}
