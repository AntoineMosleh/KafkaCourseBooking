package com.example.coursebooking.infrastructure.adapter.out.persistence;

import com.example.coursebooking.infrastructure.adapter.out.persistence.entities.CourseEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface CourseRepository extends JpaRepository<CourseEntity, UUID> {

    @Modifying
    @Query("update CourseEntity c set c.capacity = c.capacity - 1 where c.courseId = :id and c.capacity > 0")
    int tryReserve(@Param("id") UUID id);
}
