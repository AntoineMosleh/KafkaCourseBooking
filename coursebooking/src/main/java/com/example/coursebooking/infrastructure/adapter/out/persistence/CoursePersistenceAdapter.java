package com.example.coursebooking.infrastructure.adapter.out.persistence;

import com.example.coursebooking.application.port.out.CourseRepositoryPort;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public class CoursePersistenceAdapter implements CourseRepositoryPort {
    CourseRepository jpaRepo;

    public CoursePersistenceAdapter(CourseRepository jpaRepo) {
        this.jpaRepo = jpaRepo;
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepo.existsById(id);
    }

    @Override
    @Transactional
    public boolean reserveSeat(UUID id) {
        return jpaRepo.tryReserve(id) == 1;
    }
}
