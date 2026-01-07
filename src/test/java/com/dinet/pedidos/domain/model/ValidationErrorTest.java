package com.dinet.pedidos.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationErrorTest {

    @Test
    void shouldCreateValidationErrorWithDefaultConstructor() {
        ValidationError error = new ValidationError();

        assertEquals(0, error.getLineNumber());
        assertNull(error.getErrorType());
        assertNull(error.getMessage());
    }

    @Test
    void shouldCreateValidationErrorWithConstructor() {
        ValidationError error = new ValidationError(5, ErrorType.CLIENTE_NO_ENCONTRADO, "Cliente no existe");

        assertEquals(5, error.getLineNumber());
        assertEquals(ErrorType.CLIENTE_NO_ENCONTRADO, error.getErrorType());
        assertEquals("Cliente no existe", error.getMessage());
    }

    @Test
    void shouldSetAndGetFields() {
        ValidationError error = new ValidationError();
        error.setLineNumber(10);
        error.setErrorType(ErrorType.ZONA_INVALIDA);
        error.setMessage("Zona no encontrada");

        assertEquals(10, error.getLineNumber());
        assertEquals(ErrorType.ZONA_INVALIDA, error.getErrorType());
        assertEquals("Zona no encontrada", error.getMessage());
    }

    @Test
    void shouldHandleAllErrorTypes() {
        for (ErrorType type : ErrorType.values()) {
            ValidationError error = new ValidationError(1, type, "Test message");
            assertEquals(type, error.getErrorType());
        }
    }
}

