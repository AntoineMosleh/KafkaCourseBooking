package com.example.coursebooking.domain.exception;

import java.util.UUID;

public class CourseDoesNotExistException extends DomainException {

    public CourseDoesNotExistException(UUID courseId) {
        super(ErrorCode.COURSE_NOT_FOUND, "course %s does not exist".formatted(courseId));

    }
}
