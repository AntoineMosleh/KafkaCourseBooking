package com.example.coursebooking.application.service;

import com.example.coursebooking.application.dto.request.CourseBookingRequest;
import com.example.coursebooking.application.dto.response.CourseBookingResponse;
import com.example.coursebooking.application.view.CourseBookingEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class SubmitCourseBookingServiceChicagoTest {
    private FakeCourseBookingPublisher publisher;
    private SubmitCourseBookingService service;

    @BeforeEach
    void setUp() {
        publisher = new FakeCourseBookingPublisher();
        service = new SubmitCourseBookingService(publisher);
    }

    @Test
    void publishes_event_and_returns_ack() {
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingRequest req = new CourseBookingRequest(id, courseId, studentId);

        CourseBookingResponse res = service.bookACourse(req);

        CourseBookingEvent evt = publisher.last();
        assertThat(evt).isNotNull();
        assertThat(evt.id()).isEqualTo(id);
        assertThat(evt.courseId()).isEqualTo(courseId);
        assertThat(evt.studentId()).isEqualTo(studentId);

        assertThat(res.courseBookingId()).isEqualTo(id);
        assertThat(res.message()).containsIgnoringCase("received");
    }
}
