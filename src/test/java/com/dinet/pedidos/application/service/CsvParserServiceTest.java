package com.dinet.pedidos.application.service;

import com.dinet.pedidos.domain.model.ErrorType;
import com.dinet.pedidos.domain.model.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvParserServiceTest {

    private CsvParserService csvParserService;

    @BeforeEach
    void setUp() {
        csvParserService = new CsvParserService();
    }

    @Test
    void shouldParseValidCsv() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2025-08-10,PENDIENTE,ZONA1,true
                P002,CLI-456,2025-08-12,ENTREGADO,ZONA5,false
                """;

        List<CsvParserService.ParsedOrder> result = csvParserService.parse(toInputStream(csv));

        assertEquals(2, result.size());

        CsvParserService.ParsedOrder first = result.get(0);
        assertEquals("P001", first.order().getOrderNumber());
        assertEquals("CLI-123", first.order().getClientId());
        assertEquals(LocalDate.of(2025, 8, 10), first.order().getDeliveryDate());
        assertEquals(OrderStatus.PENDIENTE, first.order().getStatus());
        assertEquals("ZONA1", first.order().getZoneId());
        assertTrue(first.order().isRequiresRefrigeration());
        assertEquals(2, first.lineNumber());
        assertTrue(first.parseErrors().isEmpty());

        CsvParserService.ParsedOrder second = result.get(1);
        assertEquals("P002", second.order().getOrderNumber());
        assertEquals("CLI-456", second.order().getClientId());
        assertEquals(LocalDate.of(2025, 8, 12), second.order().getDeliveryDate());
        assertEquals(OrderStatus.ENTREGADO, second.order().getStatus());
        assertEquals("ZONA5", second.order().getZoneId());
        assertFalse(second.order().isRequiresRefrigeration());
        assertEquals(3, second.lineNumber());
    }

    @Test
    void shouldHandleInvalidDateFormat() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,invalid-date,PENDIENTE,ZONA1,true
                """;

        List<CsvParserService.ParsedOrder> result = csvParserService.parse(toInputStream(csv));

        assertEquals(1, result.size());
        CsvParserService.ParsedOrder parsed = result.get(0);
        assertNull(parsed.order().getDeliveryDate());
        assertEquals(1, parsed.parseErrors().size());
        assertEquals(ErrorType.FORMATO_INVALIDO, parsed.parseErrors().get(0).getErrorType());
    }

    @Test
    void shouldHandleInvalidStatus() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2025-08-10,INVALID_STATUS,ZONA1,true
                """;

        List<CsvParserService.ParsedOrder> result = csvParserService.parse(toInputStream(csv));

        assertEquals(1, result.size());
        CsvParserService.ParsedOrder parsed = result.get(0);
        assertNull(parsed.order().getStatus());
        assertEquals(1, parsed.parseErrors().size());
        assertEquals(ErrorType.ESTADO_INVALIDO, parsed.parseErrors().get(0).getErrorType());
    }

    @Test
    void shouldParseAllValidStatuses() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2025-08-10,PENDIENTE,ZONA1,false
                P002,CLI-123,2025-08-10,CONFIRMADO,ZONA1,false
                P003,CLI-123,2025-08-10,ENTREGADO,ZONA1,false
                """;

        List<CsvParserService.ParsedOrder> result = csvParserService.parse(toInputStream(csv));

        assertEquals(3, result.size());
        assertEquals(OrderStatus.PENDIENTE, result.get(0).order().getStatus());
        assertEquals(OrderStatus.CONFIRMADO, result.get(1).order().getStatus());
        assertEquals(OrderStatus.ENTREGADO, result.get(2).order().getStatus());
    }

    @Test
    void shouldHandleBooleanValues() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2025-08-10,PENDIENTE,ZONA1,true
                P002,CLI-123,2025-08-10,PENDIENTE,ZONA1,false
                P003,CLI-123,2025-08-10,PENDIENTE,ZONA1,TRUE
                P004,CLI-123,2025-08-10,PENDIENTE,ZONA1,FALSE
                P005,CLI-123,2025-08-10,PENDIENTE,ZONA1,
                """;

        List<CsvParserService.ParsedOrder> result = csvParserService.parse(toInputStream(csv));

        assertEquals(5, result.size());
        assertTrue(result.get(0).order().isRequiresRefrigeration());
        assertFalse(result.get(1).order().isRequiresRefrigeration());
        assertTrue(result.get(2).order().isRequiresRefrigeration());
        assertFalse(result.get(3).order().isRequiresRefrigeration());
        assertFalse(result.get(4).order().isRequiresRefrigeration());
    }

    @Test
    void shouldTrimWhitespace() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                 P001 , CLI-123 ,2025-08-10, PENDIENTE , ZONA1 ,true
                """;

        List<CsvParserService.ParsedOrder> result = csvParserService.parse(toInputStream(csv));

        assertEquals(1, result.size());
        assertEquals("P001", result.get(0).order().getOrderNumber());
        assertEquals("CLI-123", result.get(0).order().getClientId());
        assertEquals("ZONA1", result.get(0).order().getZoneId());
    }

    @Test
    void shouldHandleEmptyCsv() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                """;

        List<CsvParserService.ParsedOrder> result = csvParserService.parse(toInputStream(csv));

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldHandleCaseInsensitiveStatus() {
        String csv = """
                numeroPedido,clienteId,fechaEntrega,estado,zonaEntrega,requiereRefrigeracion
                P001,CLI-123,2025-08-10,pendiente,ZONA1,false
                P002,CLI-123,2025-08-10,Confirmado,ZONA1,false
                """;

        List<CsvParserService.ParsedOrder> result = csvParserService.parse(toInputStream(csv));

        assertEquals(2, result.size());
        assertEquals(OrderStatus.PENDIENTE, result.get(0).order().getStatus());
        assertEquals(OrderStatus.CONFIRMADO, result.get(1).order().getStatus());
    }

    private InputStream toInputStream(String content) {
        return new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));
    }
}

