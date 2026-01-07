package com.dinet.pedidos.domain.port.out;

import com.dinet.pedidos.domain.model.Order;

import java.util.List;
import java.util.Set;

public interface OrderRepository {

    void saveAll(List<Order> orders);

    Set<String> findExistingOrderNumbers(Set<String> orderNumbers);

    boolean existsByOrderNumber(String orderNumber);
}

