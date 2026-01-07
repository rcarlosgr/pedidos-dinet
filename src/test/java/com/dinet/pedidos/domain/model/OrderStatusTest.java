package com.dinet.pedidos.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OrderStatusTest {

    @Test
    void shouldReturnTrueForValidStatuses() {
        assertTrue(OrderStatus.isValid("PENDIENTE"));
        assertTrue(OrderStatus.isValid("CONFIRMADO"));
        assertTrue(OrderStatus.isValid("ENTREGADO"));
    }

    @Test
    void shouldReturnTrueForLowerCaseStatuses() {
        assertTrue(OrderStatus.isValid("pendiente"));
        assertTrue(OrderStatus.isValid("confirmado"));
        assertTrue(OrderStatus.isValid("entregado"));
    }

    @Test
    void shouldReturnTrueForMixedCaseStatuses() {
        assertTrue(OrderStatus.isValid("Pendiente"));
        assertTrue(OrderStatus.isValid("Confirmado"));
        assertTrue(OrderStatus.isValid("Entregado"));
    }

    @Test
    void shouldReturnFalseForInvalidStatuses() {
        assertFalse(OrderStatus.isValid("INVALID"));
        assertFalse(OrderStatus.isValid("CANCELLED"));
        assertFalse(OrderStatus.isValid(""));
    }

    @Test
    void shouldReturnFalseForNullStatus() {
        assertFalse(OrderStatus.isValid(null));
    }
}

