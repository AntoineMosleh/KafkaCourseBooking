package com.example.coursebooking.application.port.out;

import java.util.UUID;

public interface CourseRepositoryPort {
    boolean existsById(UUID id);

    boolean reserveSeat(UUID id);
}
