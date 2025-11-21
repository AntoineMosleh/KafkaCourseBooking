package com.example.coursebooking.infrastructure.adapter.out.persistence;

import com.example.coursebooking.infrastructure.adapter.out.persistence.entities.CourseBookingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CourseBookingRepository extends JpaRepository<CourseBookingEntity, UUID> {
}
