package com.dinet.pedidos.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    @Test
    void shouldCreateOrderWithDefaultValues() {
        Order order = new Order();

        assertNotNull(order.getId());
        assertNotNull(order.getCreatedAt());
        assertNotNull(order.getUpdatedAt());
    }

    @Test
    void shouldCreateOrderWithConstructor() {
        Order order = new Order("P001", "CLI-123", "ZONA1",
                LocalDate.of(2026, 8, 10), OrderStatus.PENDIENTE, true);

        assertNotNull(order.getId());
        assertEquals("P001", order.getOrderNumber());
        assertEquals("CLI-123", order.getClientId());
        assertEquals("ZONA1", order.getZoneId());
        assertEquals(LocalDate.of(2026, 8, 10), order.getDeliveryDate());
        assertEquals(OrderStatus.PENDIENTE, order.getStatus());
        assertTrue(order.isRequiresRefrigeration());
    }

    @Test
    void shouldSetAndGetAllFields() {
        Order order = new Order();
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        order.setId(id);
        order.setOrderNumber("P002");
        order.setClientId("CLI-456");
        order.setZoneId("ZONA2");
        order.setDeliveryDate(LocalDate.of(2026, 9, 15));
        order.setStatus(OrderStatus.CONFIRMADO);
        order.setRequiresRefrigeration(false);
        order.setCreatedAt(now);
        order.setUpdatedAt(now);

        assertEquals(id, order.getId());
        assertEquals("P002", order.getOrderNumber());
        assertEquals("CLI-456", order.getClientId());
        assertEquals("ZONA2", order.getZoneId());
        assertEquals(LocalDate.of(2026, 9, 15), order.getDeliveryDate());
        assertEquals(OrderStatus.CONFIRMADO, order.getStatus());
        assertFalse(order.isRequiresRefrigeration());
        assertEquals(now, order.getCreatedAt());
        assertEquals(now, order.getUpdatedAt());
    }
}

