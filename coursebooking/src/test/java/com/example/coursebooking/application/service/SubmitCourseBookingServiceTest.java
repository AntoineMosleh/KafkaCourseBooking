package com.example.coursebooking.application.service;

import com.example.coursebooking.application.dto.request.CourseBookingRequest;
import com.example.coursebooking.application.dto.response.CourseBookingResponse;
import com.example.coursebooking.application.port.in.SubmitCourseBookingUseCase;
import com.example.coursebooking.application.port.out.CourseBookingPublisher;
import com.example.coursebooking.application.view.CourseBookingEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SubmitCourseBookingServiceTest {

    private CourseBookingPublisher publisher;
    private SubmitCourseBookingUseCase service;

    @BeforeEach
    void setUp() {
        publisher = mock(CourseBookingPublisher.class);
        service = new SubmitCourseBookingService(publisher);
    }

    @Test
    void should_publish_event_and_return_response_with_same_id() {
        // Given
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingRequest req = new CourseBookingRequest(id, courseId, studentId);

        // When
        CourseBookingResponse res = service.bookACourse(req);

        // Then
        ArgumentCaptor<CourseBookingEvent> captor = ArgumentCaptor.forClass(CourseBookingEvent.class);
        verify(publisher).publish(captor.capture());
        CourseBookingEvent evt = captor.getValue();

        assertThat(evt.id()).isEqualTo(id);
        assertThat(evt.courseId()).isEqualTo(courseId);
        assertThat(evt.studentId()).isEqualTo(studentId);


        assertThat(res.courseBookingId()).isEqualTo(id);
        assertThat(res.message()).containsIgnoringCase("received");

        verifyNoMoreInteractions(publisher);
    }
}