package com.example.coursebooking.infrastructure.adapter.out.persistence;

import com.example.coursebooking.application.port.out.CourseBookingRepositoryPort;
import com.example.coursebooking.domain.model.CourseBooking;
import com.example.coursebooking.infrastructure.adapter.out.persistence.mapper.CourseBookingMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
public class CourseBookingPersistenceAdapter implements CourseBookingRepositoryPort {
    CourseBookingRepository jpaRepo;
    private static final Logger log = LoggerFactory.getLogger(CourseBookingPersistenceAdapter.class);

    public CourseBookingPersistenceAdapter(CourseBookingRepository jpaRepo) {
        this.jpaRepo = jpaRepo;
    }

    @Override
    public CourseBooking save(CourseBooking courseBooking) {
        try{
            var saved = jpaRepo.save(CourseBookingMapper.toEntity(courseBooking));
            return CourseBookingMapper.toDomain(saved);
        } catch (DataIntegrityViolationException ex){
            log.warn("booking {} already exists (idempotent)", courseBooking.getId());
            return courseBooking;
        }
    }
}
