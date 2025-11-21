package com.example.coursebooking.infrastructure.adapter.in.rest;

import com.example.coursebooking.application.dto.request.CourseBookingRequest;
import com.example.coursebooking.application.dto.response.CourseBookingResponse;
import com.example.coursebooking.application.port.in.SubmitCourseBookingUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/bookings")
public class CourseBookingController {
    SubmitCourseBookingUseCase submitCourseBookingUseCase;

    public CourseBookingController(SubmitCourseBookingUseCase submitCourseBookingUseCase) {
        this.submitCourseBookingUseCase = submitCourseBookingUseCase;
    }

    @PostMapping()
    public ResponseEntity<CourseBookingResponse> bookCourse(@Valid @RequestBody CourseBookingRequest request) {
        CourseBookingResponse response = submitCourseBookingUseCase.bookACourse(request);
        return ResponseEntity.accepted().body(response);
    }
}
