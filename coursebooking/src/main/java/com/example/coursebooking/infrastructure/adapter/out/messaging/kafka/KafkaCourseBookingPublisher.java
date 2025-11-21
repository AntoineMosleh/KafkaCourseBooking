package com.example.coursebooking.infrastructure.adapter.out.messaging.kafka;

import com.example.coursebooking.application.port.out.CourseBookingPublisher;
import com.example.coursebooking.application.view.CourseBookingEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class KafkaCourseBookingPublisher implements CourseBookingPublisher {

    private final KafkaTemplate<String, CourseBookingEvent> kafkaTemplate;
    private static final String TOPIC = "course-booking";

    public KafkaCourseBookingPublisher(KafkaTemplate<String, CourseBookingEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publish(CourseBookingEvent event) {
        String key = event.courseId().toString();
        kafkaTemplate.send(TOPIC,key ,event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Publish failed (topic={}, key={})", TOPIC, key, ex);
                    } else {
                        var md = result.getRecordMetadata();
                        log.info("Published to {}-{}@offset={} key={}",
                                md.topic(), md.partition(), md.offset(), key);
                    }
                });

    }
}
