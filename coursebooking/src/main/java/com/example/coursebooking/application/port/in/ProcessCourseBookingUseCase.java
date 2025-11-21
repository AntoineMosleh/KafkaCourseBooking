package com.example.coursebooking.application.port.in;

import com.example.coursebooking.application.view.CourseBookingEvent;


public interface ProcessCourseBookingUseCase {
    void process(CourseBookingEvent event);
}
