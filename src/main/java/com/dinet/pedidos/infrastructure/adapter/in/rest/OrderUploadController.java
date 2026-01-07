package com.dinet.pedidos.infrastructure.adapter.in.rest;

import com.dinet.pedidos.domain.model.UploadResult;
import com.dinet.pedidos.domain.port.in.OrderUploadUseCase;
import com.dinet.pedidos.infrastructure.adapter.in.rest.dto.ErrorResponse;
import com.dinet.pedidos.infrastructure.adapter.in.rest.dto.UploadResultResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos", description = "API para carga masiva de pedidos")
@SecurityRequirement(name = "bearer-jwt")
public class OrderUploadController {

    private static final Logger log = LoggerFactory.getLogger(OrderUploadController.class);

    private final OrderUploadUseCase orderUploadUseCase;

    public OrderUploadController(OrderUploadUseCase orderUploadUseCase) {
        this.orderUploadUseCase = orderUploadUseCase;
    }

    @Operation(
            summary = "Cargar pedidos desde archivo CSV",
            description = "Recibe un archivo CSV con pedidos, los valida y persiste los válidos. " +
                    "Requiere header Idempotency-Key para garantizar idempotencia."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Archivo procesado exitosamente",
                    content = @Content(schema = @Schema(implementation = UploadResultResponse.class))
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Solicitud inválida",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "No autorizado",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Error interno del servidor",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))
            )
    })
    @PostMapping(value = "/cargar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadOrders(
            @Parameter(description = "Archivo CSV con los pedidos", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "Clave de idempotencia única para la carga", required = true)
            @RequestHeader("Idempotency-Key") String idempotencyKey) {

        log.info("Received upload request with idempotency key: {}", idempotencyKey);

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ErrorResponse.of("BAD_REQUEST", "El archivo está vacío", MDC.get("correlationId")));
        }

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(ErrorResponse.of("BAD_REQUEST", "El header Idempotency-Key es requerido",
                            MDC.get("correlationId")));
        }

        try {
            UploadResult result = orderUploadUseCase.uploadOrders(file.getInputStream(), idempotencyKey);

            UploadResultResponse response = UploadResultResponse.from(result);

            if (result.isAlreadyProcessed()) {
                return ResponseEntity.ok(response);
            }

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IOException e) {
            log.error("Error reading file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ErrorResponse.of("INTERNAL_ERROR", "Error al leer el archivo",
                            MDC.get("correlationId")));
        }
    }
}

