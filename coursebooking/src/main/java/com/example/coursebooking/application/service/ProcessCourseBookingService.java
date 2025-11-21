package com.example.coursebooking.application.service;

import com.example.coursebooking.application.architecture.UseCase;
import com.example.coursebooking.application.dto.BookingStatus;
import com.example.coursebooking.application.port.in.ProcessCourseBookingUseCase;
import com.example.coursebooking.application.port.out.CourseBookingRepositoryPort;
import com.example.coursebooking.application.port.out.CourseBookingResponsePublisher;
import com.example.coursebooking.application.port.out.CourseRepositoryPort;
import com.example.coursebooking.application.view.CourseBookingEvent;
import com.example.coursebooking.application.view.CourseBookingResponseEvent;
import com.example.coursebooking.domain.exception.CourseDoesNotExistException;
import com.example.coursebooking.domain.exception.CourseFullException;
import com.example.coursebooking.domain.model.CourseBooking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@UseCase
public class ProcessCourseBookingService implements ProcessCourseBookingUseCase {
    private static final Logger log = LoggerFactory.getLogger(ProcessCourseBookingService.class);
    CourseBookingRepositoryPort courseBookingRepositoryPort;
    CourseRepositoryPort courseRepositoryPort;
    CourseBookingResponsePublisher courseBookingResponsePublisher;

    public ProcessCourseBookingService(CourseBookingRepositoryPort courseBookingRepositoryPort, CourseRepositoryPort courseRepositoryPort,
                                       CourseBookingResponsePublisher responsePublisher) {
        this.courseBookingRepositoryPort = courseBookingRepositoryPort;
        this.courseRepositoryPort = courseRepositoryPort;
        this.courseBookingResponsePublisher = responsePublisher;
    }

    @Override
    public void process(CourseBookingEvent event) {

        checkCourseExists(event);

        checkCourseCapacity(event);

        CourseBooking courseBooking = new CourseBooking(event.id(), event.courseId(), event.studentId());
        courseBookingRepositoryPort.save(courseBooking);

        log.info("booking {} persisted", event.id());
        courseBookingResponsePublisher.publish(new CourseBookingResponseEvent(
                event.id(), event.courseId(), event.studentId(),
                BookingStatus.SUCCESS, "OK"));
    }

    private void checkCourseExists(CourseBookingEvent event) {
        if (!courseRepositoryPort.existsById(event.courseId())) {
            log.error("course {} does not exist", event.courseId());
            throw new CourseDoesNotExistException(event.courseId());
        }
    }

    private void checkCourseCapacity(CourseBookingEvent event) {
        boolean reserved = courseRepositoryPort.reserveSeat(event.courseId());
        if (!reserved) {
            log.error("course {} is complete", event.courseId());

            courseBookingResponsePublisher.publish(new CourseBookingResponseEvent(
                    event.id(), event.courseId(), event.studentId(),
                    BookingStatus.FAILURE, "COURSE_FULL"));

            throw new CourseFullException(event.courseId());
        }
    }
}

