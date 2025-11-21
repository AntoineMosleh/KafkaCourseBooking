package com.example.coursebooking.application.port.out;

import com.example.coursebooking.application.view.CourseBookingResponseEvent;

public interface CourseBookingResponsePublisher {
    void publish(CourseBookingResponseEvent message);
}
