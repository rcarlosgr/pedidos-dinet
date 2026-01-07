package com.dinet.pedidos.infrastructure.adapter.out.persistence;

import com.dinet.pedidos.domain.model.IdempotencyRecord;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.IdempotencyJpaEntity;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper.IdempotencyMapper;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.repository.IdempotencySpringDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotencyPersistenceAdapterTest {

    @Mock
    private IdempotencySpringDataRepository repository;

    @Mock
    private IdempotencyMapper mapper;

    private IdempotencyPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new IdempotencyPersistenceAdapter(repository, mapper);
    }

    @Test
    void shouldCheckIfExists() {
        when(repository.existsByIdempotencyKeyAndFileHash("key", "hash")).thenReturn(true);

        boolean exists = adapter.exists("key", "hash");

        assertTrue(exists);
    }

    @Test
    void shouldReturnFalseWhenNotExists() {
        when(repository.existsByIdempotencyKeyAndFileHash("key", "hash")).thenReturn(false);

        boolean exists = adapter.exists("key", "hash");

        assertFalse(exists);
    }

    @Test
    void shouldSaveRecord() {
        IdempotencyRecord record = new IdempotencyRecord("key", "hash");
        IdempotencyJpaEntity entity = new IdempotencyJpaEntity();

        when(mapper.toJpaEntity(record)).thenReturn(entity);

        adapter.save(record);

        verify(repository).save(entity);
    }
}

