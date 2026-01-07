package com.dinet.pedidos.infrastructure.adapter.out.persistence;

import com.dinet.pedidos.domain.model.Client;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.ClientJpaEntity;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper.ClientMapper;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.repository.ClientSpringDataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientPersistenceAdapterTest {

    @Mock
    private ClientSpringDataRepository repository;

    @Mock
    private ClientMapper mapper;

    private ClientPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ClientPersistenceAdapter(repository, mapper);
    }

    @Test
    void shouldFindAllByIds() {
        Set<String> ids = Set.of("CLI-123", "CLI-456");
        ClientJpaEntity entity1 = new ClientJpaEntity();
        entity1.setId("CLI-123");
        ClientJpaEntity entity2 = new ClientJpaEntity();
        entity2.setId("CLI-456");

        when(repository.findAllByIdIn(ids)).thenReturn(List.of(entity1, entity2));
        when(mapper.toDomainModel(entity1)).thenReturn(new Client("CLI-123", true));
        when(mapper.toDomainModel(entity2)).thenReturn(new Client("CLI-456", true));

        Map<String, Client> result = adapter.findAllByIds(ids);

        assertEquals(2, result.size());
        assertTrue(result.containsKey("CLI-123"));
        assertTrue(result.containsKey("CLI-456"));
    }

    @Test
    void shouldReturnEmptyMapForNullIds() {
        Map<String, Client> result = adapter.findAllByIds(null);

        assertTrue(result.isEmpty());
        verify(repository, never()).findAllByIdIn(any());
    }

    @Test
    void shouldReturnEmptyMapForEmptyIds() {
        Map<String, Client> result = adapter.findAllByIds(Collections.emptySet());

        assertTrue(result.isEmpty());
        verify(repository, never()).findAllByIdIn(any());
    }

    @Test
    void shouldCheckExistsById() {
        when(repository.existsById("CLI-123")).thenReturn(true);

        boolean exists = adapter.existsById("CLI-123");

        assertTrue(exists);
    }
}

