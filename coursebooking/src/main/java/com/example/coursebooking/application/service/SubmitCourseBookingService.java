package com.example.coursebooking.application.service;

import com.example.coursebooking.application.architecture.UseCase;
import com.example.coursebooking.application.dto.request.CourseBookingRequest;
import com.example.coursebooking.application.dto.response.CourseBookingResponse;
import com.example.coursebooking.application.port.in.SubmitCourseBookingUseCase;
import com.example.coursebooking.application.port.out.CourseBookingPublisher;
import com.example.coursebooking.application.view.CourseBookingEvent;

@UseCase
public class SubmitCourseBookingService implements SubmitCourseBookingUseCase {
    private final CourseBookingPublisher courseBookingPublisher;

    public SubmitCourseBookingService(CourseBookingPublisher publisher) {
        this.courseBookingPublisher = publisher;
    }

    @Override
    public CourseBookingResponse bookACourse(CourseBookingRequest courseBookingRequest) {

        CourseBookingEvent event = new CourseBookingEvent(courseBookingRequest.id(),
                courseBookingRequest.courseId(),
                courseBookingRequest.studentId());

        courseBookingPublisher.publish(event);

        return new CourseBookingResponse(
                courseBookingRequest.id(),
                "Course booking request received successfully");
    }
}
