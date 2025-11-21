package com.example.coursebooking.application.service;

import com.example.coursebooking.application.port.out.CourseBookingPublisher;
import com.example.coursebooking.application.view.CourseBookingEvent;

public class FakeCourseBookingPublisher implements CourseBookingPublisher {
    private CourseBookingEvent last;

    @Override
    public void publish(CourseBookingEvent event) {
        this.last = event;
    }

    public CourseBookingEvent last() {
        return last;
    }
}
