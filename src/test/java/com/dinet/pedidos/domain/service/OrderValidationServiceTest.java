package com.dinet.pedidos.domain.service;

import com.dinet.pedidos.domain.model.Client;
import com.dinet.pedidos.domain.model.ErrorType;
import com.dinet.pedidos.domain.model.Order;
import com.dinet.pedidos.domain.model.OrderStatus;
import com.dinet.pedidos.domain.model.ValidationError;
import com.dinet.pedidos.domain.model.Zone;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class OrderValidationServiceTest {

    private OrderValidationService validationService;
    private Map<String, Client> clients;
    private Map<String, Zone> zones;
    private Set<String> existingOrderNumbers;
    private Set<String> processedOrderNumbers;

    @BeforeEach
    void setUp() {
        validationService = new OrderValidationService(ZoneId.of("America/Lima"));

        clients = new HashMap<>();
        clients.put("CLI-123", new Client("CLI-123", true));
        clients.put("CLI-456", new Client("CLI-456", true));
        clients.put("CLI-INACTIVE", new Client("CLI-INACTIVE", false));

        zones = new HashMap<>();
        zones.put("ZONA1", new Zone("ZONA1", true));
        zones.put("ZONA2", new Zone("ZONA2", true));
        zones.put("ZONA3", new Zone("ZONA3", false));

        existingOrderNumbers = new HashSet<>();
        processedOrderNumbers = new HashSet<>();
    }

    @Test
    void shouldValidateOrderSuccessfully() {
        Order order = createValidOrder();

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertTrue(errors.isEmpty());
    }

    @Test
    void shouldRejectNullOrderNumber() {
        Order order = createValidOrder();
        order.setOrderNumber(null);

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.NUMERO_PEDIDO_INVALIDO, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectBlankOrderNumber() {
        Order order = createValidOrder();
        order.setOrderNumber("   ");

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.NUMERO_PEDIDO_INVALIDO, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectNonAlphanumericOrderNumber() {
        Order order = createValidOrder();
        order.setOrderNumber("P001@#$");

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.NUMERO_PEDIDO_INVALIDO, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectDuplicateOrderNumberInDatabase() {
        Order order = createValidOrder();
        existingOrderNumbers.add("P001");

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.DUPLICADO, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectDuplicateOrderNumberInCurrentBatch() {
        Order order = createValidOrder();
        processedOrderNumbers.add("P001");

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.DUPLICADO, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectNonExistentClient() {
        Order order = createValidOrder();
        order.setClientId("CLI-NONEXISTENT");

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.CLIENTE_NO_ENCONTRADO, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectInactiveClient() {
        Order order = createValidOrder();
        order.setClientId("CLI-INACTIVE");

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.CLIENTE_NO_ENCONTRADO, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectNullClientId() {
        Order order = createValidOrder();
        order.setClientId(null);

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.CLIENTE_NO_ENCONTRADO, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectNonExistentZone() {
        Order order = createValidOrder();
        order.setZoneId("ZONA-INVALID");

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.ZONA_INVALIDA, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectNullZone() {
        Order order = createValidOrder();
        order.setZoneId(null);

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.ZONA_INVALIDA, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectPastDeliveryDate() {
        Order order = createValidOrder();
        order.setDeliveryDate(LocalDate.now(ZoneId.of("America/Lima")).minusDays(1));

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.FECHA_INVALIDA, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectNullDeliveryDate() {
        Order order = createValidOrder();
        order.setDeliveryDate(null);

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.FECHA_INVALIDA, errors.get(0).getErrorType());
    }

    @Test
    void shouldAcceptTodayDeliveryDate() {
        Order order = createValidOrder();
        order.setDeliveryDate(LocalDate.now(ZoneId.of("America/Lima")));

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertTrue(errors.isEmpty());
    }

    @Test
    void shouldRejectNullStatus() {
        Order order = createValidOrder();
        order.setStatus(null);

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.ESTADO_INVALIDO, errors.get(0).getErrorType());
    }

    @Test
    void shouldRejectRefrigerationInNonSupportingZone() {
        Order order = createValidOrder();
        order.setZoneId("ZONA3");
        order.setRequiresRefrigeration(true);

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(1, errors.size());
        assertEquals(ErrorType.CADENA_FRIO_NO_SOPORTADA, errors.get(0).getErrorType());
    }

    @Test
    void shouldAcceptRefrigerationInSupportingZone() {
        Order order = createValidOrder();
        order.setZoneId("ZONA1");
        order.setRequiresRefrigeration(true);

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertTrue(errors.isEmpty());
    }

    @Test
    void shouldAcceptNoRefrigerationInNonSupportingZone() {
        Order order = createValidOrder();
        order.setZoneId("ZONA3");
        order.setRequiresRefrigeration(false);

        List<ValidationError> errors = validationService.validate(
                order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertTrue(errors.isEmpty());
    }

    @Test
    void shouldReturnMultipleErrorsWhenMultipleValidationsFail() {
        Order order = new Order();
        order.setOrderNumber(null);
        order.setClientId("CLI-INVALID");
        order.setZoneId("ZONA-INVALID");
        order.setDeliveryDate(null);
        order.setStatus(null);
        order.setRequiresRefrigeration(false);

        List<ValidationError> errors = validationService.validate(
                order, 5, clients, zones, existingOrderNumbers, processedOrderNumbers);

        assertEquals(5, errors.size());
        assertEquals(5, errors.get(0).getLineNumber());
    }

    @Test
    void shouldAcceptAllValidStatusValues() {
        for (OrderStatus status : OrderStatus.values()) {
            Order order = createValidOrder();
            order.setStatus(status);

            List<ValidationError> errors = validationService.validate(
                    order, 1, clients, zones, existingOrderNumbers, processedOrderNumbers);

            assertTrue(errors.isEmpty());
        }
    }

    private Order createValidOrder() {
        return new Order(
                "P001",
                "CLI-123",
                "ZONA1",
                LocalDate.now(ZoneId.of("America/Lima")).plusDays(5),
                OrderStatus.PENDIENTE,
                false
        );
    }
}

