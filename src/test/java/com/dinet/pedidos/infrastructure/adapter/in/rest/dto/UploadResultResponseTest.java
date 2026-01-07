package com.dinet.pedidos.infrastructure.adapter.in.rest.dto;

import com.dinet.pedidos.domain.model.ErrorType;
import com.dinet.pedidos.domain.model.UploadResult;
import com.dinet.pedidos.domain.model.ValidationError;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UploadResultResponseTest {

    @Test
    void shouldMapFromUploadResult() {
        UploadResult result = new UploadResult();
        result.setTotalProcessed(10);
        result.setSaved(8);
        result.addError(new ValidationError(2, ErrorType.CLIENTE_NO_ENCONTRADO, "Cliente no encontrado"));
        result.addError(new ValidationError(5, ErrorType.ZONA_INVALIDA, "Zona inválida"));

        UploadResultResponse response = UploadResultResponse.from(result);

        assertEquals(10, response.totalProcesados());
        assertEquals(8, response.guardados());
        assertEquals(2, response.conError());
        assertEquals(2, response.errores().size());
        assertFalse(response.yaProcesado());
    }

    @Test
    void shouldMapErrorDetails() {
        UploadResult result = new UploadResult();
        result.addError(new ValidationError(3, ErrorType.FECHA_INVALIDA, "Fecha pasada"));

        UploadResultResponse response = UploadResultResponse.from(result);

        assertEquals(1, response.errores().size());
        UploadResultResponse.ErrorDetail detail = response.errores().get(0);
        assertEquals(3, detail.linea());
        assertEquals("FECHA_INVALIDA", detail.tipo());
        assertEquals("Fecha pasada", detail.mensaje());
    }

    @Test
    void shouldMapErrorsByType() {
        UploadResult result = new UploadResult();
        result.addError(new ValidationError(1, ErrorType.DUPLICADO, "Error 1"));
        result.addError(new ValidationError(2, ErrorType.DUPLICADO, "Error 2"));
        result.addError(new ValidationError(3, ErrorType.ESTADO_INVALIDO, "Error 3"));

        UploadResultResponse response = UploadResultResponse.from(result);

        assertEquals(2L, response.erroresPorTipo().get(ErrorType.DUPLICADO));
        assertEquals(1L, response.erroresPorTipo().get(ErrorType.ESTADO_INVALIDO));
    }

    @Test
    void shouldMapAlreadyProcessed() {
        UploadResult result = new UploadResult();
        result.setAlreadyProcessed(true);

        UploadResultResponse response = UploadResultResponse.from(result);

        assertTrue(response.yaProcesado());
    }

    @Test
    void shouldMapEmptyResult() {
        UploadResult result = new UploadResult();

        UploadResultResponse response = UploadResultResponse.from(result);

        assertEquals(0, response.totalProcesados());
        assertEquals(0, response.guardados());
        assertEquals(0, response.conError());
        assertTrue(response.errores().isEmpty());
        assertTrue(response.erroresPorTipo().isEmpty());
    }
}

