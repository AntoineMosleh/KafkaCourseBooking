package com.example.coursebooking.infrastructure.adapter.in.messaging.kafka;

import com.example.coursebooking.application.port.in.ProcessCourseBookingUseCase;
import com.example.coursebooking.application.view.CourseBookingEvent;
import com.example.coursebooking.domain.exception.CourseFullException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class KafkaCourseBookingListener {
    public static final String TOPIC = "course-booking";
    public static final String CONSUMER_GROUP_ID = "course-booking-service";
    private final ProcessCourseBookingUseCase processCourseBookingUseCase;

    public KafkaCourseBookingListener(ProcessCourseBookingUseCase processCourseBookingUseCase) {
        this.processCourseBookingUseCase = processCourseBookingUseCase;
    }

    @KafkaListener(topics = TOPIC, groupId = CONSUMER_GROUP_ID)
    public void onMessage(CourseBookingEvent event,
                          @Header(KafkaHeaders.RECEIVED_KEY) String key,
                          @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
                          @Header(KafkaHeaders.OFFSET) long offset) {
        try{
            log.info("Received booking message id={} courseId={} studentId={}",
                    event.id(), event.courseId(), event.studentId());
            log.info("CourseBooking request key={} part={} offset={} id={}", key, partition, offset, event.id());
            processCourseBookingUseCase.process(event);
        } catch (CourseFullException e) {
            log.warn("Course full handled for courseId={}, bookingId={}", event.courseId(), event.id());
        }

    }
}
