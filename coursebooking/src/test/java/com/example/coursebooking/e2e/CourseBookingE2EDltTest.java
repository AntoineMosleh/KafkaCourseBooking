package com.example.coursebooking.e2e;

import com.example.coursebooking.application.dto.request.CourseBookingRequest;
import com.example.coursebooking.application.dto.response.CourseBookingResponse;
import com.example.coursebooking.application.view.CourseBookingEvent;
import com.example.coursebooking.infrastructure.adapter.out.persistence.CourseBookingRepository;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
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

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CourseBookingE2EDltTest extends BaseE2E {

    private final String consumerGroup = "e2e-dlt-" + UUID.randomUUID();
    @Autowired
    TestRestTemplate http;
    @Autowired
    EmbeddedKafkaBroker embeddedKafka;
    @Autowired
    CourseBookingRepository bookingRepo;
    private Consumer<String, CourseBookingEvent> dltConsumer;

    @BeforeEach
    void setUp() {
        dltConsumer = buildConsumer(consumerGroup, CourseBookingEvent.class);
        embeddedKafka.consumeFromAnEmbeddedTopic(dltConsumer, "course-booking.DLT");

        drainTopic(dltConsumer);
    }

    @AfterEach
    void tearDown() {
        if (dltConsumer != null) {
            dltConsumer.close(Duration.ofSeconds(1));
        }
    }

    @Test
    void http_to_kafka_flow_should_route_to_DLT_when_course_does_not_exist() {
        // Given
        UUID courseId = UUID.randomUUID();
        UUID bookingId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();

        var body = new CourseBookingRequest(bookingId, courseId, studentId);

        // When
        ResponseEntity<CourseBookingResponse> httpResp = http.exchange(
                "/api/v1/bookings",
                HttpMethod.POST,
                new HttpEntity<>(body, jsonHeaders()),
                CourseBookingResponse.class
        );

        // Then
        assertThat(httpResp.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        // Attendre et récupérer le message DLT correspondant à ce booking
        ConsumerRecord<String, CourseBookingEvent> dltRecord = waitForSpecificRecord(
                dltConsumer,
                bookingId,
                CourseBookingEvent::id,
                KAFKA_TIMEOUT
        );

        CourseBookingEvent dltEvent = dltRecord.value();
        assertThat(dltEvent).isNotNull();
        assertThat(dltEvent.id()).isEqualTo(bookingId);
        assertThat(dltEvent.courseId()).isEqualTo(courseId);
        assertThat(dltEvent.studentId()).isEqualTo(studentId);

        // Vérifier les headers DLT
        assertHeaderEquals(dltRecord, "kafka_dlt-exception-fqcn",
                "org.springframework.kafka.listener.ListenerExecutionFailedException");

        String causeFqcn = tryGetHeader(dltRecord, "kafka_dlt-exception-cause-fqcn");
        if (causeFqcn != null) {
            assertThat(causeFqcn).contains("CourseDoesNotExistException");
        } else {
            assertHeaderContains(dltRecord, "kafka_dlt-exception-message", "CourseDoesNotExistException");
        }

        String causeMsg = tryGetHeader(dltRecord, "kafka_dlt-exception-cause-message");
        if (causeMsg != null) {
            assertThat(causeMsg).contains(courseId.toString());
        } else {
            assertHeaderContains(dltRecord, "kafka_dlt-exception-message", courseId.toString());
        }

        // Then on verifie que la réservation n'a pas été persistée
        assertThat(bookingRepo.findById(bookingId)).isEmpty();
    }

    private void assertHeaderEquals(ConsumerRecord<?, ?> rec, String headerKey, String expectedValue) {
        Header h = rec.headers().lastHeader(headerKey);
        assertThat(h).as("header %s should exist", headerKey).isNotNull();
        assertThat(new String(h.value(), StandardCharsets.UTF_8)).isEqualTo(expectedValue);
    }

    private void assertHeaderContains(ConsumerRecord<?, ?> rec, String headerKey, String expectedSubstring) {
        Header h = rec.headers().lastHeader(headerKey);
        assertThat(h).as("header %s should exist", headerKey).isNotNull();
        assertThat(new String(h.value(), StandardCharsets.UTF_8)).contains(expectedSubstring);
    }

    private String tryGetHeader(ConsumerRecord<?, ?> rec, String headerKey) {
        Header h = rec.headers().lastHeader(headerKey);
        return h == null ? null : new String(h.value(), StandardCharsets.UTF_8);
    }
}