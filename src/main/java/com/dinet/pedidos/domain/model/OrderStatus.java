package com.dinet.pedidos.domain.model;

public enum OrderStatus {
    PENDIENTE,
    CONFIRMADO,
    ENTREGADO;

    public static boolean isValid(String value) {
        if (value == null) return false;
        try {
            OrderStatus.valueOf(value.toUpperCase());
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}

