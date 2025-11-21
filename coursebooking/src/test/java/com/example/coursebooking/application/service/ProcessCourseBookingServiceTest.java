package com.example.coursebooking.application.service;

import com.example.coursebooking.application.dto.BookingStatus;
import com.example.coursebooking.application.port.out.CourseBookingRepositoryPort;
import com.example.coursebooking.application.port.out.CourseBookingResponsePublisher;
import com.example.coursebooking.application.port.out.CourseRepositoryPort;
import com.example.coursebooking.application.view.CourseBookingEvent;
import com.example.coursebooking.application.view.CourseBookingResponseEvent;
import com.example.coursebooking.domain.exception.CourseDoesNotExistException;
import com.example.coursebooking.domain.exception.CourseFullException;
import com.example.coursebooking.domain.model.CourseBooking;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class ProcessCourseBookingServiceTest {

    private CourseBookingRepositoryPort bookingRepo;
    private CourseRepositoryPort courseRepo;
    private CourseBookingResponsePublisher responsePublisher;
    private ProcessCourseBookingService service;

    @BeforeEach
    void setUp() {
        bookingRepo = mock(CourseBookingRepositoryPort.class);
        courseRepo = mock(CourseRepositoryPort.class);
        responsePublisher = mock(CourseBookingResponsePublisher.class);
        service = new ProcessCourseBookingService(bookingRepo, courseRepo, responsePublisher);
    }

    @Test
    void should_persist_and_publish_success_when_course_exists_and_has_capacity() {
        // Given
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingEvent event = new CourseBookingEvent(id, courseId, studentId);

        when(courseRepo.existsById(courseId)).thenReturn(true);
        when(courseRepo.reserveSeat(courseId)).thenReturn(true);

        // When
        service.process(event);

        // Then
        ArgumentCaptor<CourseBooking> bookingCaptor = ArgumentCaptor.forClass(CourseBooking.class);
        verify(bookingRepo).save(bookingCaptor.capture());
        CourseBooking saved = bookingCaptor.getValue();
        assertThat(saved.getId()).isEqualTo(id);
        assertThat(saved.getCourseId()).isEqualTo(courseId);
        assertThat(saved.getStudentId()).isEqualTo(studentId);

        ArgumentCaptor<CourseBookingResponseEvent> responseCaptor =
                ArgumentCaptor.forClass(CourseBookingResponseEvent.class);
        verify(responsePublisher).publish(responseCaptor.capture());
        assertThat(responseCaptor.getValue().status()).isEqualTo(BookingStatus.SUCCESS);

        verify(courseRepo).existsById(courseId);
        verify(courseRepo).reserveSeat(courseId);
        verifyNoMoreInteractions(courseRepo, bookingRepo, responsePublisher);
    }

    @Test
    void should_throw_and_not_persist_or_publish_when_course_does_not_exist() {
        // Given
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingEvent event = new CourseBookingEvent(id, courseId, studentId);

        when(courseRepo.existsById(courseId)).thenReturn(false);

        // When / Then
        assertThatThrownBy(() -> service.process(event))
                .isInstanceOf(CourseDoesNotExistException.class)
                .hasMessage("course %s does not exist".formatted(courseId));

        verify(courseRepo).existsById(courseId);
        verifyNoInteractions(bookingRepo, responsePublisher);
    }

    @Test
    void should_publish_failure_and_throw_when_course_is_full() {
        // Given
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingEvent event = new CourseBookingEvent(id, courseId, studentId);

        when(courseRepo.existsById(courseId)).thenReturn(true);
        when(courseRepo.reserveSeat(courseId)).thenReturn(false);

        // When / Then
        assertThatThrownBy(() -> service.process(event))
                .isInstanceOf(CourseFullException.class)
                .hasMessage("course %s is complete".formatted(courseId));

        ArgumentCaptor<CourseBookingResponseEvent> captor =
                ArgumentCaptor.forClass(CourseBookingResponseEvent.class);
        verify(responsePublisher).publish(captor.capture());
        assertThat(captor.getValue().status()).isEqualTo(BookingStatus.FAILURE);

        verify(courseRepo).existsById(courseId);
        verify(courseRepo).reserveSeat(courseId);
        verifyNoInteractions(bookingRepo);
    }
}
