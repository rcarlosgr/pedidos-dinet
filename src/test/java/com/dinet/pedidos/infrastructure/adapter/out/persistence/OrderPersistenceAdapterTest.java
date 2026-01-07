package com.dinet.pedidos.infrastructure.adapter.out.persistence;

import com.dinet.pedidos.domain.model.Order;
import com.dinet.pedidos.domain.model.OrderStatus;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.OrderJpaEntity;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper.OrderMapper;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.repository.OrderSpringDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderPersistenceAdapterTest {

    @Mock
    private OrderSpringDataRepository repository;

    @Mock
    private OrderMapper mapper;

    private OrderPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new OrderPersistenceAdapter(repository, mapper);
    }

    @Test
    void shouldSaveAllOrders() {
        Order order = new Order("P001", "CLI-123", "ZONA1",
                LocalDate.now(), OrderStatus.PENDIENTE, false);
        OrderJpaEntity entity = new OrderJpaEntity();

        when(mapper.toJpaEntity(any(Order.class))).thenReturn(entity);

        adapter.saveAll(List.of(order));

        verify(repository).saveAll(any());
    }

    @Test
    void shouldFindExistingOrderNumbers() {
        Set<String> orderNumbers = Set.of("P001", "P002");
        when(repository.findExistingOrderNumbers(orderNumbers)).thenReturn(Set.of("P001"));

        Set<String> result = adapter.findExistingOrderNumbers(orderNumbers);

        assertEquals(1, result.size());
        assertTrue(result.contains("P001"));
    }

    @Test
    void shouldReturnEmptySetForNullOrderNumbers() {
        Set<String> result = adapter.findExistingOrderNumbers(null);

        assertTrue(result.isEmpty());
        verify(repository, never()).findExistingOrderNumbers(any());
    }

    @Test
    void shouldReturnEmptySetForEmptyOrderNumbers() {
        Set<String> result = adapter.findExistingOrderNumbers(Collections.emptySet());

        assertTrue(result.isEmpty());
        verify(repository, never()).findExistingOrderNumbers(any());
    }

    @Test
    void shouldCheckExistsByOrderNumber() {
        when(repository.existsByOrderNumber("P001")).thenReturn(true);

        boolean exists = adapter.existsByOrderNumber("P001");

        assertTrue(exists);
    }

    @Test
    void shouldReturnFalseForNonExistentOrderNumber() {
        when(repository.existsByOrderNumber("P999")).thenReturn(false);

        boolean exists = adapter.existsByOrderNumber("P999");

        assertFalse(exists);
    }
}

