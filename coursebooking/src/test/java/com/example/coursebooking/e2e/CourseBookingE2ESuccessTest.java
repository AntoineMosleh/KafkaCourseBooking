package com.example.coursebooking.e2e;

import com.example.coursebooking.application.dto.request.CourseBookingRequest;
import com.example.coursebooking.application.dto.response.CourseBookingResponse;
import com.example.coursebooking.application.view.CourseBookingResponseEvent;
import com.example.coursebooking.infrastructure.adapter.out.persistence.CourseBookingRepository;
import com.example.coursebooking.infrastructure.adapter.out.persistence.CourseRepository;
import com.example.coursebooking.infrastructure.adapter.out.persistence.entities.CourseBookingEntity;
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

class CourseBookingE2ESuccessTest extends BaseE2E {

    private final String consumerGroup = "e2e-success-" + UUID.randomUUID();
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
    void http_to_kafka_flow_success_should_persist_booking_decrement_capacity_and_emit_success_response() {

        //Given
        UUID courseId = UUID.randomUUID();
        courseRepo.saveAndFlush(CourseEntity.builder()
                .courseId(courseId)
                .name("Spring Boot Basics")
                .capacity(2)
                .build());

        UUID bookingId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingRequest reqBody = new CourseBookingRequest(bookingId, courseId, studentId);


        //When
        ResponseEntity<CourseBookingResponse> httpResp = http.exchange(
                "/api/v1/bookings",
                HttpMethod.POST,
                new HttpEntity<>(reqBody, jsonHeaders()),
                CourseBookingResponse.class
        );

        //Then
        assertThat(httpResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(httpResp.getBody()).isNotNull();
        assertThat(httpResp.getBody().courseBookingId()).isEqualTo(bookingId);
        assertThat(httpResp.getBody().message()).containsIgnoringCase("received");


        // Check le topic de réponse Kafka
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
        assertThat(resp.status().name()).isEqualTo("SUCCESS");
        assertThat(resp.reason()).isEqualTo("OK");


        // Ici on regarde si on BD tout est OK
        Optional<CourseBookingEntity> saved = bookingRepo.findById(bookingId);
        assertThat(saved).isPresent();
        assertThat(saved.get().getCourseId()).isEqualTo(courseId);
        assertThat(saved.get().getStudentId()).isEqualTo(studentId);

        // Capacité décrémentée
        int remaining = courseRepo.findById(courseId).orElseThrow().getCapacity();
        assertThat(remaining).isEqualTo(1);
    }

}