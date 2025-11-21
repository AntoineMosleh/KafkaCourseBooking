package com.example.coursebooking.application.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CourseBookingRequest(
        @NotNull UUID id,
        @NotNull UUID courseId,
        @NotNull UUID studentId
) {
}
