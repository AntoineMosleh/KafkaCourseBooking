package com.example.coursebooking.application.dto.response;

import java.util.UUID;

public record CourseBookingResponse(
        UUID courseBookingId,
        String message
) {
}
