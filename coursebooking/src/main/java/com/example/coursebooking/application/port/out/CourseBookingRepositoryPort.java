package com.example.coursebooking.application.port.out;

import com.example.coursebooking.domain.model.CourseBooking;

public interface CourseBookingRepositoryPort {
    CourseBooking save(CourseBooking courseBooking);
}
