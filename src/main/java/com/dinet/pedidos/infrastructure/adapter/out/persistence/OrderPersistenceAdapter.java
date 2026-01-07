package com.dinet.pedidos.infrastructure.adapter.out.persistence;

import com.dinet.pedidos.domain.model.Order;
import com.dinet.pedidos.domain.port.out.OrderRepository;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.OrderJpaEntity;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper.OrderMapper;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.repository.OrderSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Repository
public class OrderPersistenceAdapter implements OrderRepository {

    private final OrderSpringDataRepository repository;
    private final OrderMapper mapper;

    public OrderPersistenceAdapter(OrderSpringDataRepository repository, OrderMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public void saveAll(List<Order> orders) {
        List<OrderJpaEntity> entities = orders.stream()
                .map(mapper::toJpaEntity)
                .toList();
        repository.saveAll(entities);
    }

    @Override
    public Set<String> findExistingOrderNumbers(Set<String> orderNumbers) {
        if (orderNumbers == null || orderNumbers.isEmpty()) {
            return Collections.emptySet();
        }
        return repository.findExistingOrderNumbers(orderNumbers);
    }

    @Override
    public boolean existsByOrderNumber(String orderNumber) {
        return repository.existsByOrderNumber(orderNumber);
    }
}

