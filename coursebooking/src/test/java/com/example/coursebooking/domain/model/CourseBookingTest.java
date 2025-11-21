package com.example.coursebooking.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourseBookingTest {
    @Test
    void should_create_courseBooking_when_all_fields_are_valid() {
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBooking courseBooking = new CourseBooking(courseId, studentId);

        assertThat(courseBooking.getCourseId()).isEqualTo(courseId);
        assertThat(courseBooking.getStudentId()).isEqualTo(studentId);

    }

    @Test
    void should_throw_exception_when_courseId_and_studentId_is_null_or_blank() {
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        assertThatThrownBy(() -> new CourseBooking(null, studentId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("CourseId and studentId must not be null");

        assertThatThrownBy(() -> new CourseBooking(courseId, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("CourseId and studentId must not be null");
    }
}
