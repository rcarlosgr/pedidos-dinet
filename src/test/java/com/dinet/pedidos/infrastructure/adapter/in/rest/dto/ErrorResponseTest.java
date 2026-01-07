package com.dinet.pedidos.infrastructure.adapter.in.rest.dto;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ErrorResponseTest {

    @Test
    void shouldCreateErrorResponseWithoutDetails() {
        ErrorResponse response = ErrorResponse.of("BAD_REQUEST", "Invalid input", "corr-123");

        assertEquals("BAD_REQUEST", response.code());
        assertEquals("Invalid input", response.message());
        assertTrue(response.details().isEmpty());
        assertEquals("corr-123", response.correlationId());
    }

    @Test
    void shouldCreateErrorResponseWithDetails() {
        List<String> details = List.of("Field 'name' is required", "Field 'email' is invalid");
        ErrorResponse response = ErrorResponse.of("VALIDATION_ERROR", "Validation failed", details, "corr-456");

        assertEquals("VALIDATION_ERROR", response.code());
        assertEquals("Validation failed", response.message());
        assertEquals(2, response.details().size());
        assertEquals("Field 'name' is required", response.details().get(0));
        assertEquals("corr-456", response.correlationId());
    }

    @Test
    void shouldCreateWithNullCorrelationId() {
        ErrorResponse response = ErrorResponse.of("ERROR", "Something went wrong", null);

        assertEquals("ERROR", response.code());
        assertNull(response.correlationId());
    }
}

