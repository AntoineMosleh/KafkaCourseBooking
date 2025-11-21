package com.example.coursebooking.domain.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StudentTest {
    @Test
    void should_create_student_when_all_fields_are_valid() {
        Student student = new Student("Antoine Mosleh");

        assertThat(student.getStudentName()).isEqualTo("Antoine Mosleh");

    }

    @Test
    void should_throw_exception_when_studentName_is_null_or_blank() {

        assertThatThrownBy(() -> new Student(""))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Student name must not be null or blank");

        assertThatThrownBy(() -> new Student(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Student name must not be null or blank");
    }
}
