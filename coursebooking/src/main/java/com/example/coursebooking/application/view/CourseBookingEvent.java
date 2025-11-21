package com.example.coursebooking.application.view;

import java.util.UUID;

public record CourseBookingEvent(
        UUID id,
        UUID courseId,
        UUID studentId
) {
}
