package com.example.coursebooking.application.service;

import com.example.coursebooking.application.port.out.CourseBookingResponsePublisher;
import com.example.coursebooking.application.view.CourseBookingResponseEvent;

import java.util.ArrayList;
import java.util.List;

public class FakeCourseBookingResponsePublisher implements CourseBookingResponsePublisher {
    private final List<CourseBookingResponseEvent> published = new ArrayList<>();
    private CourseBookingResponseEvent last;

    @Override
    public void publish(CourseBookingResponseEvent message) {
        last = message;
        published.add(message);
    }

    public CourseBookingResponseEvent last() {
        return last;
    }

    public boolean isEmpty() {
        return published.isEmpty();
    }
}
