package com.example.coursebooking.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CourseTest {
    @Test
    void should_create_course_when_all_fields_are_valid() {
        Course course = new Course("Python for Beginners", 5);

        assertThat(course.getCourseName()).isEqualTo("Python for Beginners");

    }

    @Test
    void should_throw_exception_when_courseName_is_null_or_blank() {

        assertThatThrownBy(() -> new Course("", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Course name must not be null or blank");

        assertThatThrownBy(() -> new Course(null, 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Course name must not be null or blank");
    }

}
