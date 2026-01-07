package com.dinet.pedidos.infrastructure.adapter.in.rest;

import com.dinet.pedidos.domain.model.ErrorType;
import com.dinet.pedidos.domain.model.UploadResult;
import com.dinet.pedidos.domain.model.ValidationError;
import com.dinet.pedidos.domain.port.in.OrderUploadUseCase;
import com.dinet.pedidos.infrastructure.adapter.in.rest.dto.UploadResultResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderUploadControllerTest {

    @Mock
    private OrderUploadUseCase orderUploadUseCase;

    private OrderUploadController controller;

    @BeforeEach
    void setUp() {
        controller = new OrderUploadController(orderUploadUseCase);
    }

    @Test
    void shouldUploadOrdersSuccessfully() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "pedidos.csv", "text/csv",
                "numeroPedido,clienteId\nP001,CLI-123".getBytes()
        );

        UploadResult result = new UploadResult();
        result.setTotalProcessed(1);
        result.setSaved(1);

        when(orderUploadUseCase.uploadOrders(any(InputStream.class), eq("test-key"))).thenReturn(result);

        ResponseEntity<?> response = controller.uploadOrders(file, "test-key");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        UploadResultResponse body = (UploadResultResponse) response.getBody();
        assertEquals(1, body.totalProcesados());
        assertEquals(1, body.guardados());
    }

    @Test
    void shouldReturnBadRequestForEmptyFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "pedidos.csv", "text/csv", new byte[0]
        );

        ResponseEntity<?> response = controller.uploadOrders(file, "test-key");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void shouldReturnBadRequestForBlankIdempotencyKey() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "pedidos.csv", "text/csv", "content".getBytes()
        );

        ResponseEntity<?> response = controller.uploadOrders(file, "   ");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void shouldReturnBadRequestForNullIdempotencyKey() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "pedidos.csv", "text/csv", "content".getBytes()
        );

        ResponseEntity<?> response = controller.uploadOrders(file, null);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void shouldReturnAlreadyProcessed() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "pedidos.csv", "text/csv", "content".getBytes()
        );

        UploadResult result = new UploadResult();
        result.setAlreadyProcessed(true);

        when(orderUploadUseCase.uploadOrders(any(InputStream.class), eq("test-key"))).thenReturn(result);

        ResponseEntity<?> response = controller.uploadOrders(file, "test-key");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        UploadResultResponse body = (UploadResultResponse) response.getBody();
        assertTrue(body.yaProcesado());
    }

    @Test
    void shouldReturnResultWithErrors() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "pedidos.csv", "text/csv", "content".getBytes()
        );

        UploadResult result = new UploadResult();
        result.setTotalProcessed(5);
        result.setSaved(3);
        result.addError(new ValidationError(2, ErrorType.CLIENTE_NO_ENCONTRADO, "Error"));
        result.addError(new ValidationError(4, ErrorType.ZONA_INVALIDA, "Error"));

        when(orderUploadUseCase.uploadOrders(any(InputStream.class), eq("test-key"))).thenReturn(result);

        ResponseEntity<?> response = controller.uploadOrders(file, "test-key");

        assertEquals(HttpStatus.OK, response.getStatusCode());
        UploadResultResponse body = (UploadResultResponse) response.getBody();
        assertEquals(5, body.totalProcesados());
        assertEquals(3, body.guardados());
        assertEquals(2, body.conError());
    }
}
