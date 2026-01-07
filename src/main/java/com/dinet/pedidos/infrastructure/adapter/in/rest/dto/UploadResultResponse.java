package com.dinet.pedidos.infrastructure.adapter.in.rest.dto;

import com.dinet.pedidos.domain.model.ErrorType;
import com.dinet.pedidos.domain.model.UploadResult;

import java.util.List;
import java.util.Map;

public record UploadResultResponse(
        int totalProcesados,
        int guardados,
        int conError,
        List<ErrorDetail> errores,
        Map<ErrorType, Long> erroresPorTipo,
        boolean yaProcesado
) {
    public record ErrorDetail(int linea, String tipo, String mensaje) {}

    public static UploadResultResponse from(UploadResult result) {
        List<ErrorDetail> errorDetails = result.getErrors().stream()
                .map(e -> new ErrorDetail(e.getLineNumber(), e.getErrorType().name(), e.getMessage()))
                .toList();

        return new UploadResultResponse(
                result.getTotalProcessed(),
                result.getSaved(),
                result.getWithErrors(),
                errorDetails,
                result.getErrorsByType(),
                result.isAlreadyProcessed()
        );
    }
}

