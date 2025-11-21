package com.example.coursebooking.infrastructure.adapter.in.messaging.kafka;

import com.example.coursebooking.application.port.in.ProcessCourseBookingUseCase;
import com.example.coursebooking.application.view.CourseBookingEvent;
import com.example.coursebooking.domain.exception.CourseFullException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatCode;
import static org.mockito.Mockito.*;

class KafkaCourseBookingListenerTest {

    @Test
    void onMessage_should_delegate_to_usecase() {
        // Given
        ProcessCourseBookingUseCase useCase = mock(ProcessCourseBookingUseCase.class);
        KafkaCourseBookingListener listener = new KafkaCourseBookingListener(useCase);

        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingEvent event = new CourseBookingEvent(id, courseId, studentId);

        String key = courseId.toString();
        int partition = 1;
        long offset = 42L;

        // When
        listener.onMessage(event, key, partition, offset);

        // Then
        var captor = ArgumentCaptor.forClass(CourseBookingEvent.class);
        verify(useCase).process(captor.capture());
        CourseBookingEvent passed = captor.getValue();

        assertThat(passed.id()).isEqualTo(id);
        assertThat(passed.courseId()).isEqualTo(courseId);
        assertThat(passed.studentId()).isEqualTo(studentId);

        verifyNoMoreInteractions(useCase);
    }

    @Test
    void onMessage_should_swallow_CourseFullException_and_not_throw() {
        // Given
        ProcessCourseBookingUseCase useCase = mock(ProcessCourseBookingUseCase.class);
        KafkaCourseBookingListener listener = new KafkaCourseBookingListener(useCase);

        UUID id = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        CourseBookingEvent event = new CourseBookingEvent(id, courseId, studentId);

        doThrow(new CourseFullException(courseId)).when(useCase).process(event);

        // When
        assertThatCode(() ->
                listener.onMessage(event, courseId.toString(), 0, 1L)
        ).doesNotThrowAnyException();

        verify(useCase).process(event);
        verifyNoMoreInteractions(useCase);
    }
}