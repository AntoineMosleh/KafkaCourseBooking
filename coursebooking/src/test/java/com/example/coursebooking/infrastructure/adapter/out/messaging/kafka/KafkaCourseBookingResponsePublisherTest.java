package com.example.coursebooking.infrastructure.adapter.out.messaging.kafka;

import com.example.coursebooking.application.dto.BookingStatus;
import com.example.coursebooking.application.view.CourseBookingResponseEvent;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.TopicPartition;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.kafka.support.SendResult;
import org.springframework.messaging.Message;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class KafkaCourseBookingResponsePublisherTest {

    private KafkaTemplate<String, CourseBookingResponseEvent> template;
    private KafkaCourseBookingResponsePublisher publisher;

    @BeforeEach
    void setUp() {
        template = mock(KafkaTemplate.class);
        publisher = new KafkaCourseBookingResponsePublisher(template);
    }

    @Test
    void publish_should_send_message_with_topic_key_and_correlation_header_success() {
        // Given
        UUID bookingId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        var msg = new CourseBookingResponseEvent(
                bookingId, courseId, studentId, BookingStatus.SUCCESS, "OK");

        String topic = "course-booking-response";
        int partition = 1;
        long offset = 10L;
        var md = new RecordMetadata(new TopicPartition(topic, partition),
                0L, offset, System.currentTimeMillis(), Long.valueOf(-1),
                bookingId.toString().getBytes(StandardCharsets.UTF_8).length, 0);
        @SuppressWarnings("unchecked")
        CompletableFuture<SendResult<String, CourseBookingResponseEvent>> fut =
                CompletableFuture.completedFuture(new SendResult<>(null, md));
        when(template.send(any(Message.class))).thenReturn(fut);

        // When
        publisher.publish(msg);

        // Then
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Message<CourseBookingResponseEvent>> captor =
                ArgumentCaptor.forClass((Class) Message.class);

        verify(template).send(captor.capture());
        var sent = captor.getValue();


        assertThat(sent.getPayload()).isEqualTo(msg);

        assertThat(sent.getHeaders().get(KafkaHeaders.TOPIC, String.class))
                .isEqualTo(topic);
        assertThat(sent.getHeaders().get(KafkaHeaders.KEY, String.class))
                .isEqualTo(bookingId.toString());
        assertThat(sent.getHeaders().get("correlationId", String.class))
                .isEqualTo(bookingId.toString());

        verifyNoMoreInteractions(template);
    }

    @Test
    void publish_should_still_call_send_when_send_fails() {
        // Given
        UUID bookingId = UUID.randomUUID();
        var msg = new CourseBookingResponseEvent(
                bookingId, UUID.randomUUID(), UUID.randomUUID(),
                BookingStatus.FAILURE, "COURSE_FULL");

        when(template.send(any(Message.class)))
                .thenReturn(CompletableFuture.failedFuture(new RuntimeException("broker down")));

        // When
        publisher.publish(msg);

        // Then
        verify(template).send(any(Message.class));
        verifyNoMoreInteractions(template);
    }
}