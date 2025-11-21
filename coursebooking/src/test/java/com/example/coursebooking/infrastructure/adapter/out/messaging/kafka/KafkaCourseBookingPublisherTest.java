package com.example.coursebooking.infrastructure.adapter.out.messaging.kafka;

import com.example.coursebooking.application.view.CourseBookingEvent;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class KafkaCourseBookingPublisherTest {

    private KafkaTemplate<String, CourseBookingEvent> kafkaTemplate;
    private KafkaCourseBookingPublisher publisher;

    @BeforeEach
    void setUp() {
        kafkaTemplate = mock(KafkaTemplate.class);
        publisher = new KafkaCourseBookingPublisher(kafkaTemplate);
    }

    @Test
    void publish_should_send_with_courseId_as_key_and_event_as_value_success() {
        // Given
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingEvent event = new CourseBookingEvent(id, courseId, studentId);

        String topic = "course-booking";
        String key = courseId.toString();


        var pr = new ProducerRecord<>(topic, key, event);
        var md = new RecordMetadata(new TopicPartition(topic, 0), 0L, 10L, System.currentTimeMillis(), Long.valueOf(-1), key.getBytes(StandardCharsets.UTF_8).length, 0);
        var sr = new SendResult<>(pr, md);
        when(kafkaTemplate.send(eq(topic), eq(key), eq(event)))
                .thenReturn(CompletableFuture.completedFuture(sr));

        // When
        publisher.publish(event);

        // Then
        verify(kafkaTemplate).send(eq(topic), eq(key), eq(event));
        verifyNoMoreInteractions(kafkaTemplate);
    }

    @Test
    void publish_should_still_call_send_when_send_fails() {
        // Given
        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingEvent event = new CourseBookingEvent(id, courseId, studentId);

        String topic = "course-booking";
        String key = courseId.toString();

        when(kafkaTemplate.send(eq(topic), eq(key), eq(event)))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));

        // When
        publisher.publish(event);

        // Then
        verify(kafkaTemplate).send(eq(topic), eq(key), eq(event));
        verifyNoMoreInteractions(kafkaTemplate);
    }
}