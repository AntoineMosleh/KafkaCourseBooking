package com.example.coursebooking.domain.model;

import lombok.Getter;

import java.util.UUID;
@Getter
public class CourseBooking {
    private final UUID id;
    private final UUID courseId;
    private final UUID studentId;

    public CourseBooking(UUID courseId, UUID studentId) {
        if (courseId == null || studentId == null) {
            throw new IllegalArgumentException("CourseId and studentId must not be null");
        }
        this.id = UUID.randomUUID();
        this.courseId = courseId;
        this.studentId = studentId;
    }

    public CourseBooking(UUID bookingId, UUID courseId, UUID studentId) {
        if (bookingId == null || courseId == null || studentId == null) {
            throw new IllegalArgumentException("BookingId, courseId and studentId must not be null");
        }
        this.id = bookingId;
        this.courseId = courseId;
        this.studentId = studentId;
    }
}
