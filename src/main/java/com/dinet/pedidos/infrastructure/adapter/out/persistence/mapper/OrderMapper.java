package com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper;

import com.dinet.pedidos.domain.model.Order;
import com.dinet.pedidos.domain.model.OrderStatus;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.OrderJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class OrderMapper {

    public OrderJpaEntity toJpaEntity(Order order) {
        OrderJpaEntity entity = new OrderJpaEntity();
        entity.setId(order.getId());
        entity.setOrderNumber(order.getOrderNumber());
        entity.setClientId(order.getClientId());
        entity.setZoneId(order.getZoneId());
        entity.setDeliveryDate(order.getDeliveryDate());
        entity.setStatus(order.getStatus().name());
        entity.setRequiresRefrigeration(order.isRequiresRefrigeration());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());
        return entity;
    }

    public Order toDomainModel(OrderJpaEntity entity) {
        Order order = new Order();
        order.setId(entity.getId());
        order.setOrderNumber(entity.getOrderNumber());
        order.setClientId(entity.getClientId());
        order.setZoneId(entity.getZoneId());
        order.setDeliveryDate(entity.getDeliveryDate());
        order.setStatus(OrderStatus.valueOf(entity.getStatus()));
        order.setRequiresRefrigeration(entity.isRequiresRefrigeration());
        order.setCreatedAt(entity.getCreatedAt());
        order.setUpdatedAt(entity.getUpdatedAt());
        return order;
    }
}

