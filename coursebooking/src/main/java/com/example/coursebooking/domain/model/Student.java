package com.example.coursebooking.domain.model;

import lombok.Getter;

import java.util.UUID;

@Getter
public class Student {
    private final UUID studentId;
    private final String studentName;

    public Student(String studentName) {
        if (studentName == null || studentName.isBlank()) {
            throw new IllegalArgumentException("Student name must not be null or blank");
        }
        this.studentId = UUID.randomUUID();
        this.studentName = studentName;
    }
}
