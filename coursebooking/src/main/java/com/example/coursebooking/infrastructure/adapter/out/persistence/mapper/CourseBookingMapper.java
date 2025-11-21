package com.example.coursebooking.infrastructure.adapter.out.persistence.mapper;

import com.example.coursebooking.domain.model.CourseBooking;
import com.example.coursebooking.infrastructure.adapter.out.persistence.entities.CourseBookingEntity;

public class CourseBookingMapper {
    public static CourseBookingEntity toEntity(CourseBooking courseBooking) {
        return CourseBookingEntity.builder()
                .id(courseBooking.getId())
                .courseId(courseBooking.getCourseId())
                .studentId(courseBooking.getStudentId())
                .build();
    }

    public static CourseBooking toDomain(CourseBookingEntity entity) {
        return new CourseBooking(
                entity.getId(),
                entity.getCourseId(),
                entity.getStudentId()
        );
    }
}
