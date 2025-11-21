package com.example.coursebooking.application.view;

import com.example.coursebooking.application.dto.BookingStatus;

import java.util.UUID;

public record CourseBookingResponseEvent(
        UUID bookingId,
        UUID courseId,
        UUID studentId,
        BookingStatus status,
        String reason
) {
}
