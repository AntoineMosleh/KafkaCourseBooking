package com.example.coursebooking.infrastructure.adapter.out.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.util.UUID;

@Entity
@Table(name = "course_booking")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseBookingEntity {
    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID courseId;

    @Column(nullable = false)
    private UUID studentId;
}
