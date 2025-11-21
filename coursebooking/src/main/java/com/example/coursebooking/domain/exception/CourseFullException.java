package com.example.coursebooking.domain.exception;

import java.util.UUID;

public class CourseFullException extends DomainException {
    public CourseFullException(UUID courseId) {
        super(ErrorCode.COURSE_FULL, "course %s is complete".formatted(courseId));

    }
}