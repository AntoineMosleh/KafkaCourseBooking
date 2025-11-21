package com.example.coursebooking.e2e;

import com.example.coursebooking.application.dto.BookingStatus;
import com.example.coursebooking.application.dto.request.CourseBookingRequest;
import com.example.coursebooking.application.dto.response.CourseBookingResponse;
import com.example.coursebooking.application.view.CourseBookingResponseEvent;
import com.example.coursebooking.infrastructure.adapter.out.persistence.CourseBookingRepository;
import com.example.coursebooking.infrastructure.adapter.out.persistence.CourseRepository;
import com.example.coursebooking.infrastructure.adapter.out.persistence.entities.CourseEntity;
import org.apache.kafka.clients.consumer.Consumer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.test.EmbeddedKafkaBroker;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;


class CourseBookingE2EFailureFullTest extends BaseE2E {

    private final String consumerGroup = "e2e-failure-" + UUID.randomUUID();
    @Autowired
    TestRestTemplate http;
    @Autowired
    EmbeddedKafkaBroker embeddedKafka;
    @Autowired
    CourseRepository courseRepo;
    @Autowired
    CourseBookingRepository bookingRepo;
    private Consumer<String, CourseBookingResponseEvent> responseConsumer;

    @BeforeEach
    void setUp() {
        responseConsumer = buildConsumer(consumerGroup, CourseBookingResponseEvent.class);
        embeddedKafka.consumeFromAnEmbeddedTopic(responseConsumer, "course-booking-response");

        drainTopic(responseConsumer);
    }

    @AfterEach
    void tearDown() {
        if (responseConsumer != null) {
            responseConsumer.close(Duration.ofSeconds(1));
        }
    }

    @Test
    void http_to_kafka_flow_should_emit_failure_response_and_not_persist_when_course_is_full() {
        // Given
        UUID courseId = UUID.randomUUID();
        courseRepo.saveAndFlush(CourseEntity.builder()
                .courseId(courseId)
                .name("Kafka for Beginners")
                .capacity(0)
                .build());

        UUID bookingId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        var reqBody = new CourseBookingRequest(bookingId, courseId, studentId);

        // When
        ResponseEntity<CourseBookingResponse> httpResp = http.exchange(
                "/api/v1/bookings",
                HttpMethod.POST,
                new HttpEntity<>(reqBody, jsonHeaders()),
                CourseBookingResponse.class
        );

        // Then
        assertThat(httpResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        CourseBookingResponseEvent resp = waitForSpecificMessage(
                responseConsumer,
                bookingId,
                CourseBookingResponseEvent::bookingId,
                KAFKA_TIMEOUT
        );

        assertThat(resp).isNotNull();
        assertThat(resp.bookingId()).isEqualTo(bookingId);
        assertThat(resp.courseId()).isEqualTo(courseId);
        assertThat(resp.studentId()).isEqualTo(studentId);
        assertThat(resp.status()).isEqualTo(BookingStatus.FAILURE);
        assertThat(resp.reason()).isEqualTo("COURSE_FULL");

        // Vérifier que la réservation n'a PAS été persistée
        Optional<?> booking = bookingRepo.findById(bookingId);
        assertThat(booking).isEmpty();

        // Vérifier que la capacité du cours est toujours à 0
        int remaining = courseRepo.findById(courseId).orElseThrow().getCapacity();
        assertThat(remaining).isEqualTo(0);
    }

}