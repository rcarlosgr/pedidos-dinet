package com.dinet.pedidos.domain.service;

import com.dinet.pedidos.domain.model.Client;
import com.dinet.pedidos.domain.model.ErrorType;
import com.dinet.pedidos.domain.model.Order;
import com.dinet.pedidos.domain.model.OrderStatus;
import com.dinet.pedidos.domain.model.ValidationError;
import com.dinet.pedidos.domain.model.Zone;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public class OrderValidationService {

    private static final Pattern ALPHANUMERIC_PATTERN = Pattern.compile("^[a-zA-Z0-9-]+$");
    private final ZoneId timezone;

    public OrderValidationService(ZoneId timezone) {
        this.timezone = timezone;
    }

    public List<ValidationError> validate(Order order, int lineNumber,
                                          Map<String, Client> clients,
                                          Map<String, Zone> zones,
                                          Set<String> existingOrderNumbers,
                                          Set<String> processedOrderNumbers) {

        List<ValidationError> errors = new ArrayList<>();

        validateOrderNumber(order.getOrderNumber(), lineNumber, existingOrderNumbers, processedOrderNumbers, errors);
        validateClient(order.getClientId(), lineNumber, clients, errors);
        validateZone(order.getZoneId(), lineNumber, zones, errors);
        validateDeliveryDate(order.getDeliveryDate(), lineNumber, errors);
        validateStatus(order.getStatus(), lineNumber, errors);
        validateRefrigeration(order, lineNumber, zones, errors);

        return errors;
    }

    private void validateOrderNumber(String orderNumber, int lineNumber,
                                     Set<String> existingOrderNumbers,
                                     Set<String> processedOrderNumbers,
                                     List<ValidationError> errors) {
        if (orderNumber == null || orderNumber.isBlank()) {
            errors.add(new ValidationError(lineNumber, ErrorType.NUMERO_PEDIDO_INVALIDO,
                    "El número de pedido es requerido"));
            return;
        }

        if (!ALPHANUMERIC_PATTERN.matcher(orderNumber).matches()) {
            errors.add(new ValidationError(lineNumber, ErrorType.NUMERO_PEDIDO_INVALIDO,
                    "El número de pedido debe ser alfanumérico: " + orderNumber));
            return;
        }

        if (existingOrderNumbers.contains(orderNumber) || processedOrderNumbers.contains(orderNumber)) {
            errors.add(new ValidationError(lineNumber, ErrorType.DUPLICADO,
                    "El número de pedido ya existe: " + orderNumber));
        }
    }

    private void validateClient(String clientId, int lineNumber,
                                Map<String, Client> clients, List<ValidationError> errors) {
        if (clientId == null || clientId.isBlank()) {
            errors.add(new ValidationError(lineNumber, ErrorType.CLIENTE_NO_ENCONTRADO,
                    "El cliente ID es requerido"));
            return;
        }

        Client client = clients.get(clientId);
        if (client == null) {
            errors.add(new ValidationError(lineNumber, ErrorType.CLIENTE_NO_ENCONTRADO,
                    "Cliente no encontrado: " + clientId));
        } else if (!client.isActive()) {
            errors.add(new ValidationError(lineNumber, ErrorType.CLIENTE_NO_ENCONTRADO,
                    "Cliente inactivo: " + clientId));
        }
    }

    private void validateZone(String zoneId, int lineNumber,
                              Map<String, Zone> zones, List<ValidationError> errors) {
        if (zoneId == null || zoneId.isBlank()) {
            errors.add(new ValidationError(lineNumber, ErrorType.ZONA_INVALIDA,
                    "La zona es requerida"));
            return;
        }

        if (!zones.containsKey(zoneId)) {
            errors.add(new ValidationError(lineNumber, ErrorType.ZONA_INVALIDA,
                    "Zona no encontrada: " + zoneId));
        }
    }

    private void validateDeliveryDate(LocalDate deliveryDate, int lineNumber, List<ValidationError> errors) {
        if (deliveryDate == null) {
            errors.add(new ValidationError(lineNumber, ErrorType.FECHA_INVALIDA,
                    "La fecha de entrega es requerida"));
            return;
        }

        LocalDate today = LocalDate.now(timezone);
        if (deliveryDate.isBefore(today)) {
            errors.add(new ValidationError(lineNumber, ErrorType.FECHA_INVALIDA,
                    "La fecha de entrega no puede ser pasada: " + deliveryDate));
        }
    }

    private void validateStatus(OrderStatus status, int lineNumber, List<ValidationError> errors) {
        if (status == null) {
            errors.add(new ValidationError(lineNumber, ErrorType.ESTADO_INVALIDO,
                    "El estado es requerido"));
        }
    }

    private void validateRefrigeration(Order order, int lineNumber,
                                       Map<String, Zone> zones, List<ValidationError> errors) {
        if (!order.isRequiresRefrigeration()) {
            return;
        }

        Zone zone = zones.get(order.getZoneId());
        if (zone != null && !zone.isSupportsRefrigeration()) {
            errors.add(new ValidationError(lineNumber, ErrorType.CADENA_FRIO_NO_SOPORTADA,
                    "La zona " + order.getZoneId() + " no soporta refrigeración"));
        }
    }
}

