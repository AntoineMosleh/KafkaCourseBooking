package com.example.coursebooking.infrastructure.adapter.out.persistence.mapper;

import com.example.coursebooking.domain.model.CourseBooking;
import com.example.coursebooking.infrastructure.adapter.out.persistence.entities.CourseBookingEntity;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CourseBookingMapperTest {

    @Test
    void toEntity_should_map_all_fields() {
        // Given
        var id = UUID.randomUUID();
        var courseId = UUID.randomUUID();
        var studentId = UUID.randomUUID();
        var domain = new CourseBooking(id, courseId, studentId);

        // When
        CourseBookingEntity entity = CourseBookingMapper.toEntity(domain);

        // Then
        assertThat(entity.getId()).isEqualTo(id);
        assertThat(entity.getCourseId()).isEqualTo(courseId);
        assertThat(entity.getStudentId()).isEqualTo(studentId);
    }

    @Test
    void toDomain_should_map_all_fields() {
        // Given
        var id = UUID.randomUUID();
        var courseId = UUID.randomUUID();
        var studentId = UUID.randomUUID();
        var entity = CourseBookingEntity.builder()
                .id(id)
                .courseId(courseId)
                .studentId(studentId)
                .build();

        // When
        CourseBooking domain = CourseBookingMapper.toDomain(entity);

        // Then
        assertThat(domain.getId()).isEqualTo(id);
        assertThat(domain.getCourseId()).isEqualTo(courseId);
        assertThat(domain.getStudentId()).isEqualTo(studentId);
    }

    @Test
    void roundtrip_should_preserve_values() {
        var original = new CourseBooking(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
        var back = CourseBookingMapper.toDomain(CourseBookingMapper.toEntity(original));
        assertThat(back.getId()).isEqualTo(original.getId());
        assertThat(back.getCourseId()).isEqualTo(original.getCourseId());
        assertThat(back.getStudentId()).isEqualTo(original.getStudentId());
    }
}