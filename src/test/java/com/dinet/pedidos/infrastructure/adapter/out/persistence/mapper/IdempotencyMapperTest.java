package com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper;

import com.dinet.pedidos.domain.model.IdempotencyRecord;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.IdempotencyJpaEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IdempotencyMapperTest {

    private IdempotencyMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new IdempotencyMapper();
    }

    @Test
    void shouldMapDomainToJpaEntity() {
        IdempotencyRecord record = new IdempotencyRecord("test-key", "abc123hash");

        IdempotencyJpaEntity entity = mapper.toJpaEntity(record);

        assertEquals(record.getId(), entity.getId());
        assertEquals("test-key", entity.getIdempotencyKey());
        assertEquals("abc123hash", entity.getFileHash());
        assertEquals(record.getCreatedAt(), entity.getCreatedAt());
    }

    @Test
    void shouldPreserveAllFields() {
        IdempotencyRecord record = new IdempotencyRecord("another-key", "xyz789hash");

        IdempotencyJpaEntity entity = mapper.toJpaEntity(record);

        assertNotNull(entity.getId());
        assertNotNull(entity.getCreatedAt());
        assertEquals("another-key", entity.getIdempotencyKey());
        assertEquals("xyz789hash", entity.getFileHash());
    }
}

