package com.dinet.pedidos.application.service;

import com.dinet.pedidos.application.dto.OrderCsvRow;
import com.dinet.pedidos.domain.model.ErrorType;
import com.dinet.pedidos.domain.model.Order;
import com.dinet.pedidos.domain.model.OrderStatus;
import com.dinet.pedidos.domain.model.ValidationError;
import com.opencsv.bean.CsvToBeanBuilder;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

@Service
public class CsvParserService {

    public record ParsedOrder(Order order, int lineNumber, List<ValidationError> parseErrors) {}

    public List<ParsedOrder> parse(InputStream inputStream) {
        List<ParsedOrder> result = new ArrayList<>();

        InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);
        List<OrderCsvRow> rows = new CsvToBeanBuilder<OrderCsvRow>(reader)
                .withType(OrderCsvRow.class)
                .withIgnoreLeadingWhiteSpace(true)
                .withIgnoreEmptyLine(true)
                .build()
                .parse();

        int lineNumber = 2;
        for (OrderCsvRow row : rows) {
            List<ValidationError> parseErrors = new ArrayList<>();
            Order order = convertToOrder(row, lineNumber, parseErrors);
            result.add(new ParsedOrder(order, lineNumber, parseErrors));
            lineNumber++;
        }

        return result;
    }

    private Order convertToOrder(OrderCsvRow row, int lineNumber, List<ValidationError> errors) {
        Order order = new Order();

        order.setOrderNumber(trim(row.getOrderNumber()));
        order.setClientId(trim(row.getClientId()));
        order.setZoneId(trim(row.getZone()));

        LocalDate deliveryDate = parseDate(row.getDeliveryDate(), lineNumber, errors);
        order.setDeliveryDate(deliveryDate);

        OrderStatus status = parseStatus(row.getStatus(), lineNumber, errors);
        order.setStatus(status);

        boolean requiresRefrigeration = parseBoolean(row.getRequiresRefrigeration());
        order.setRequiresRefrigeration(requiresRefrigeration);

        return order;
    }

    private String trim(String value) {
        return value != null ? value.trim() : null;
    }

    private LocalDate parseDate(String value, int lineNumber, List<ValidationError> errors) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            errors.add(new ValidationError(lineNumber, ErrorType.FORMATO_INVALIDO,
                    "Formato de fecha inválido: " + value));
            return null;
        }
    }

    private OrderStatus parseStatus(String value, int lineNumber, List<ValidationError> errors) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return OrderStatus.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, ErrorType.ESTADO_INVALIDO,
                    "Estado inválido: " + value + ". Valores permitidos: PENDIENTE, CONFIRMADO, ENTREGADO"));
            return null;
        }
    }

    private boolean parseBoolean(String value) {
        return "true".equalsIgnoreCase(value != null ? value.trim() : "");
    }
}

