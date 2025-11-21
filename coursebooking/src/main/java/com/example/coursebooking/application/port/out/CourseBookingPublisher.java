package com.example.coursebooking.application.port.out;

import com.example.coursebooking.application.view.CourseBookingEvent;

public interface CourseBookingPublisher {
    void publish(CourseBookingEvent event);
}
