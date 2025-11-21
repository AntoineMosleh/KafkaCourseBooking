package com.example.coursebooking.application.service;

import com.example.coursebooking.application.port.out.CourseBookingRepositoryPort;
import com.example.coursebooking.domain.model.CourseBooking;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class InMemoryCourseBookingRepository implements CourseBookingRepositoryPort {
    private final List<CourseBooking> saved = new ArrayList<>();

    @Override
    public CourseBooking save(CourseBooking courseBooking) {
        saved.add(courseBooking);
        return courseBooking;
    }

    public List<CourseBooking> allSaved() {
        return Collections.unmodifiableList(saved);
    }

    public boolean isEmpty() {
        return saved.isEmpty();
    }
}
