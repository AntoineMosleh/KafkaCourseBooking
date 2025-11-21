package com.example.coursebooking.application.port.in;

import com.example.coursebooking.application.dto.request.CourseBookingRequest;
import com.example.coursebooking.application.dto.response.CourseBookingResponse;


public interface SubmitCourseBookingUseCase {
    CourseBookingResponse bookACourse(CourseBookingRequest courseBookingRequest);
}
