package com.dinet.pedidos.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UploadResultTest {

    @Test
    void shouldAddErrorAndUpdateCounter() {
        UploadResult result = new UploadResult();

        result.addError(new ValidationError(1, ErrorType.CLIENTE_NO_ENCONTRADO, "Test error"));

        assertEquals(1, result.getWithErrors());
        assertEquals(1, result.getErrors().size());
        assertEquals(1L, result.getErrorsByType().get(ErrorType.CLIENTE_NO_ENCONTRADO));
    }

    @Test
    void shouldGroupErrorsByType() {
        UploadResult result = new UploadResult();

        result.addError(new ValidationError(1, ErrorType.CLIENTE_NO_ENCONTRADO, "Error 1"));
        result.addError(new ValidationError(2, ErrorType.CLIENTE_NO_ENCONTRADO, "Error 2"));
        result.addError(new ValidationError(3, ErrorType.ZONA_INVALIDA, "Error 3"));

        assertEquals(3, result.getWithErrors());
        assertEquals(2L, result.getErrorsByType().get(ErrorType.CLIENTE_NO_ENCONTRADO));
        assertEquals(1L, result.getErrorsByType().get(ErrorType.ZONA_INVALIDA));
    }

    @Test
    void shouldIncrementSaved() {
        UploadResult result = new UploadResult();

        result.incrementSaved();
        result.incrementSaved();
        result.incrementSaved();

        assertEquals(3, result.getSaved());
    }

    @Test
    void shouldIncrementTotalProcessed() {
        UploadResult result = new UploadResult();

        result.incrementTotalProcessed();
        result.incrementTotalProcessed();

        assertEquals(2, result.getTotalProcessed());
    }

    @Test
    void shouldInitializeWithEmptyCollections() {
        UploadResult result = new UploadResult();

        assertNotNull(result.getErrors());
        assertTrue(result.getErrors().isEmpty());
        assertNotNull(result.getErrorsByType());
        assertTrue(result.getErrorsByType().isEmpty());
    }

    @Test
    void shouldHandleAlreadyProcessedFlag() {
        UploadResult result = new UploadResult();

        assertFalse(result.isAlreadyProcessed());

        result.setAlreadyProcessed(true);

        assertTrue(result.isAlreadyProcessed());
    }
}

