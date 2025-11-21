package com.example.coursebooking.infrastructure.adapter.out.messaging.kafka;

import com.example.coursebooking.application.port.out.CourseBookingResponsePublisher;
import com.example.coursebooking.application.view.CourseBookingResponseEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class KafkaCourseBookingResponsePublisher implements CourseBookingResponsePublisher {

    private static final String TOPIC = "course-booking-response";
    private final KafkaTemplate<String, CourseBookingResponseEvent> template;

    public KafkaCourseBookingResponsePublisher(
            KafkaTemplate<String, CourseBookingResponseEvent> template) {
        this.template = template;
    }

    @Override
    public void publish(CourseBookingResponseEvent msg) {
        String key = msg.bookingId().toString();
        var message = MessageBuilder.withPayload(msg)
                .setHeader(KafkaHeaders.TOPIC, TOPIC)
                .setHeader(KafkaHeaders.KEY, key)
                .setHeader("correlationId", key)
                .build();

        template.send(message).whenComplete((res, ex) -> {
            if (ex != null) {
                log.error("Publish response failed (key={})", key, ex);
            } else {
                var md = res.getRecordMetadata();
                log.info("Response {} published to {}-{}@offset={} for bookingId={}",
                        msg.status(), md.topic(), md.partition(), md.offset(), key);
            }
        });
    }
}