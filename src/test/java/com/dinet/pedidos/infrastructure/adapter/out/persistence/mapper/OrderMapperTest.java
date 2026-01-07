package com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper;

import com.dinet.pedidos.domain.model.Order;
import com.dinet.pedidos.domain.model.OrderStatus;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.OrderJpaEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderMapperTest {

    private OrderMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new OrderMapper();
    }

    @Test
    void shouldMapDomainToJpaEntity() {
        Order order = new Order();
        order.setId(UUID.randomUUID());
        order.setOrderNumber("P001");
        order.setClientId("CLI-123");
        order.setZoneId("ZONA1");
        order.setDeliveryDate(LocalDate.of(2026, 8, 10));
        order.setStatus(OrderStatus.PENDIENTE);
        order.setRequiresRefrigeration(true);
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        OrderJpaEntity entity = mapper.toJpaEntity(order);

        assertEquals(order.getId(), entity.getId());
        assertEquals(order.getOrderNumber(), entity.getOrderNumber());
        assertEquals(order.getClientId(), entity.getClientId());
        assertEquals(order.getZoneId(), entity.getZoneId());
        assertEquals(order.getDeliveryDate(), entity.getDeliveryDate());
        assertEquals(order.getStatus().name(), entity.getStatus());
        assertEquals(order.isRequiresRefrigeration(), entity.isRequiresRefrigeration());
        assertEquals(order.getCreatedAt(), entity.getCreatedAt());
        assertEquals(order.getUpdatedAt(), entity.getUpdatedAt());
    }

    @Test
    void shouldMapJpaEntityToDomain() {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(UUID.randomUUID());
        entity.setOrderNumber("P002");
        entity.setClientId("CLI-456");
        entity.setZoneId("ZONA2");
        entity.setDeliveryDate(LocalDate.of(2026, 9, 15));
        entity.setStatus("CONFIRMADO");
        entity.setRequiresRefrigeration(false);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        Order order = mapper.toDomainModel(entity);

        assertEquals(entity.getId(), order.getId());
        assertEquals(entity.getOrderNumber(), order.getOrderNumber());
        assertEquals(entity.getClientId(), order.getClientId());
        assertEquals(entity.getZoneId(), order.getZoneId());
        assertEquals(entity.getDeliveryDate(), order.getDeliveryDate());
        assertEquals(OrderStatus.CONFIRMADO, order.getStatus());
        assertEquals(entity.isRequiresRefrigeration(), order.isRequiresRefrigeration());
        assertEquals(entity.getCreatedAt(), order.getCreatedAt());
        assertEquals(entity.getUpdatedAt(), order.getUpdatedAt());
    }

    @Test
    void shouldMapAllStatusValues() {
        for (OrderStatus status : OrderStatus.values()) {
            Order order = new Order();
            order.setId(UUID.randomUUID());
            order.setStatus(status);
            order.setCreatedAt(LocalDateTime.now());
            order.setUpdatedAt(LocalDateTime.now());

            OrderJpaEntity entity = mapper.toJpaEntity(order);
            assertEquals(status.name(), entity.getStatus());

            Order mapped = mapper.toDomainModel(entity);
            assertEquals(status, mapped.getStatus());
        }
    }
}

