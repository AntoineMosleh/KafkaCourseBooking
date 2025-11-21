package com.example.coursebooking.infrastructure.adapter.in.rest;

import com.example.coursebooking.application.dto.request.CourseBookingRequest;
import com.example.coursebooking.application.dto.response.CourseBookingResponse;
import com.example.coursebooking.application.port.in.SubmitCourseBookingUseCase;
import com.example.coursebooking.infrastructure.adapter.in.rest.error.GlobalExceptionHandler;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(controllers = CourseBookingController.class)
@Import(GlobalExceptionHandler.class)
class CourseBookingControllerTest {

    @Resource
    MockMvc mvc;

    @Resource
    ObjectMapper om;

    @MockBean
    SubmitCourseBookingUseCase submitCourseBookingUseCase;

    @Test
    void post_should_return_202_and_delegate_to_usecase() throws Exception {
        // Given
        var id = UUID.randomUUID();
        var courseId = UUID.randomUUID();
        var studentId = UUID.randomUUID();
        var req = new CourseBookingRequest(id, courseId, studentId);
        var res = new CourseBookingResponse(id, "Course booking request received successfully");

        when(submitCourseBookingUseCase.bookACourse(req)).thenReturn(res);

        // When/Then
        mvc.perform(post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(om.writeValueAsString(req)))
                .andExpect(status().isAccepted())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.courseBookingId").value(id.toString()))
                .andExpect(jsonPath("$.message").exists());


        ArgumentCaptor<CourseBookingRequest> captor = ArgumentCaptor.forClass(CourseBookingRequest.class);
        verify(submitCourseBookingUseCase).bookACourse(captor.capture());
        assertThat(captor.getValue().id()).isEqualTo(id);
        assertThat(captor.getValue().courseId()).isEqualTo(courseId);
        assertThat(captor.getValue().studentId()).isEqualTo(studentId);
    }

    @Test
    void post_should_return_400_when_validation_fails() throws Exception {
        // Given: id manquant → @NotNull déclenche MethodArgumentNotValidException
        var payload = """
                {
                  "courseId": "%s",
                  "studentId": "%s"
                }
                """.formatted(UUID.randomUUID(), UUID.randomUUID());

        // When/Then
        mvc.perform(post("/api/v1/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors.id").exists());
    }
}