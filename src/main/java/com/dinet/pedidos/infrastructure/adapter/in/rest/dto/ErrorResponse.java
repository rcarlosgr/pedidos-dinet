package com.dinet.pedidos.infrastructure.adapter.in.rest.dto;

import java.util.List;

public record ErrorResponse(
        String code,
        String message,
        List<String> details,
        String correlationId
) {
    public static ErrorResponse of(String code, String message, String correlationId) {
        return new ErrorResponse(code, message, List.of(), correlationId);
    }

    public static ErrorResponse of(String code, String message, List<String> details, String correlationId) {
        return new ErrorResponse(code, message, details, correlationId);
    }
}

