package com.example.coursebooking.application.service;

import com.example.coursebooking.application.dto.BookingStatus;
import com.example.coursebooking.application.view.CourseBookingEvent;
import com.example.coursebooking.domain.exception.CourseDoesNotExistException;
import com.example.coursebooking.domain.exception.CourseFullException;
import com.example.coursebooking.domain.model.CourseBooking;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ProcessCourseBookingServiceChicagoTest {

    InMemoryCourseBookingRepository bookingRepo;
    InMemoryCourseRepository courseRepo;
    FakeCourseBookingResponsePublisher responsePublisher;
    ProcessCourseBookingService service;

    @BeforeEach
    void setUp() {
        bookingRepo = new InMemoryCourseBookingRepository();
        courseRepo = new InMemoryCourseRepository();
        responsePublisher = new FakeCourseBookingResponsePublisher();
        service = new ProcessCourseBookingService(bookingRepo::save, courseRepo, responsePublisher);
    }

    @Test
    void persists_and_publishes_success_when_course_exists_and_has_capacity() {
        UUID courseId = UUID.randomUUID();
        courseRepo.putCourse(courseId, 2);

        UUID bookingId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        service.process(new CourseBookingEvent(bookingId, courseId, studentId));

        assertThat(bookingRepo.allSaved()).hasSize(1);
        CourseBooking saved = bookingRepo.allSaved().getFirst();
        assertThat(saved.getId()).isEqualTo(bookingId);
        assertThat(saved.getCourseId()).isEqualTo(courseId);
        assertThat(saved.getStudentId()).isEqualTo(studentId);

        assertThat(responsePublisher.last()).isNotNull();
        assertThat(responsePublisher.last().status()).isEqualTo(BookingStatus.SUCCESS);
        assertThat(responsePublisher.last().courseId()).isEqualTo(courseId);

        assertThat(courseRepo.capacityOf(courseId)).isEqualTo(1);
    }

    @Test
    void throws_and_does_not_persist_or_publish_when_course_does_not_exist() {
        UUID courseId = UUID.randomUUID();
        UUID bookingId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        assertThatThrownBy(() -> service.process(new CourseBookingEvent(bookingId, courseId, studentId)))
                .isInstanceOf(CourseDoesNotExistException.class);

        assertThat(bookingRepo.isEmpty()).isTrue();
        assertThat(responsePublisher.isEmpty()).isTrue();
    }

    @Test
    void publishes_failure_and_throws_when_course_is_full() {
        UUID courseId = UUID.randomUUID();
        courseRepo.putCourse(courseId, 0);

        UUID bookingId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        assertThatThrownBy(() -> service.process(new CourseBookingEvent(bookingId, courseId, studentId)))
                .isInstanceOf(CourseFullException.class);

        assertThat(bookingRepo.isEmpty()).isTrue();

        assertThat(responsePublisher.last()).isNotNull();
        assertThat(responsePublisher.last().status()).isEqualTo(BookingStatus.FAILURE);
        assertThat(responsePublisher.last().courseId()).isEqualTo(courseId);

        assertThat(courseRepo.capacityOf(courseId)).isEqualTo(0);
    }
}
