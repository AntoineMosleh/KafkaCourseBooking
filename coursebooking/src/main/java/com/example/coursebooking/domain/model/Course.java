package com.example.coursebooking.domain.model;

import lombok.Getter;

import java.util.UUID;
@Getter
public class Course {
    private final UUID courseId;
    private final String courseName;
    private int capacity;

    public Course(String courseName, int capacity) {
        if (courseName == null || courseName.isBlank() || capacity <= 0) {
            throw new IllegalArgumentException("Course name must not be null or blank");
        }
        this.courseId = UUID.randomUUID();
        this.courseName = courseName;
        this.capacity = capacity;
    }
}
