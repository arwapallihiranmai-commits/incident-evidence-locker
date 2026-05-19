package com.internship.tool.exception;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.ResponseEntity;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleNotFoundShouldReturn404() {
        HttpServletRequest request = request("/api/incidents/1");

        ResponseEntity<?> response = handler.handleNotFound(new ResourceNotFoundException("Missing"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void handleBadRequestShouldReturn400() {
        HttpServletRequest request = request("/api/incidents");

        ResponseEntity<?> response = handler.handleBadRequest(new BadRequestException("Bad data"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(response.getBody()).isNotNull();
    }

    @Test
    void handleGenericShouldReturn500() {
        HttpServletRequest request = request("/api/incidents");

        ResponseEntity<?> response = handler.handleGeneric(new RuntimeException("Boom"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody()).isNotNull();
    }

    private HttpServletRequest request(String uri) {
        HttpServletRequest request = Mockito.mock(HttpServletRequest.class);
        Mockito.when(request.getRequestURI()).thenReturn(uri);
        return request;
    }
}
