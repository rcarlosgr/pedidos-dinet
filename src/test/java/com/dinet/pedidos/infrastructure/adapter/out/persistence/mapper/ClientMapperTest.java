package com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper;

import com.dinet.pedidos.domain.model.Client;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.ClientJpaEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientMapperTest {

    private ClientMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ClientMapper();
    }

    @Test
    void shouldMapJpaEntityToDomain() {
        ClientJpaEntity entity = new ClientJpaEntity();
        entity.setId("CLI-123");
        entity.setActive(true);

        Client client = mapper.toDomainModel(entity);

        assertEquals("CLI-123", client.getId());
        assertTrue(client.isActive());
    }

    @Test
    void shouldMapInactiveClient() {
        ClientJpaEntity entity = new ClientJpaEntity();
        entity.setId("CLI-456");
        entity.setActive(false);

        Client client = mapper.toDomainModel(entity);

        assertEquals("CLI-456", client.getId());
        assertFalse(client.isActive());
    }
}

