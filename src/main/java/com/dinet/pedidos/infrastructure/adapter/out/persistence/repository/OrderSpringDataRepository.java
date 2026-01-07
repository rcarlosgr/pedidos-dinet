package com.dinet.pedidos.infrastructure.adapter.out.persistence.repository;

import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.OrderJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;
import java.util.UUID;

public interface OrderSpringDataRepository extends JpaRepository<OrderJpaEntity, UUID> {

    boolean existsByOrderNumber(String orderNumber);

    @Query("SELECT o.orderNumber FROM OrderJpaEntity o WHERE o.orderNumber IN :orderNumbers")
    Set<String> findExistingOrderNumbers(@Param("orderNumbers") Set<String> orderNumbers);
}

