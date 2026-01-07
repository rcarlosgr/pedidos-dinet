package com.dinet.pedidos.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class IdempotencyRecordTest {

    @Test
    void shouldCreateRecordWithDefaultConstructor() {
        IdempotencyRecord record = new IdempotencyRecord();

        assertNotNull(record.getId());
        assertNotNull(record.getCreatedAt());
    }

    @Test
    void shouldCreateRecordWithConstructor() {
        IdempotencyRecord record = new IdempotencyRecord("test-key", "hash123");

        assertNotNull(record.getId());
        assertEquals("test-key", record.getIdempotencyKey());
        assertEquals("hash123", record.getFileHash());
        assertNotNull(record.getCreatedAt());
    }

    @Test
    void shouldSetAndGetFields() {
        IdempotencyRecord record = new IdempotencyRecord();
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();

        record.setId(id);
        record.setIdempotencyKey("key-456");
        record.setFileHash("hash456");
        record.setCreatedAt(now);

        assertEquals(id, record.getId());
        assertEquals("key-456", record.getIdempotencyKey());
        assertEquals("hash456", record.getFileHash());
        assertEquals(now, record.getCreatedAt());
    }
}

