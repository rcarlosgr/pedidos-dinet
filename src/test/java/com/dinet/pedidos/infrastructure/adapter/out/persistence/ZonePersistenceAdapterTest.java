package com.dinet.pedidos.infrastructure.adapter.out.persistence;

import com.dinet.pedidos.domain.model.Zone;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.ZoneJpaEntity;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper.ZoneMapper;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.repository.ZoneSpringDataRepository;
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
class ZonePersistenceAdapterTest {

    @Mock
    private ZoneSpringDataRepository repository;

    @Mock
    private ZoneMapper mapper;

    private ZonePersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new ZonePersistenceAdapter(repository, mapper);
    }

    @Test
    void shouldFindAllByIds() {
        Set<String> ids = Set.of("ZONA1", "ZONA2");
        ZoneJpaEntity entity1 = new ZoneJpaEntity();
        entity1.setId("ZONA1");
        ZoneJpaEntity entity2 = new ZoneJpaEntity();
        entity2.setId("ZONA2");

        when(repository.findAllByIdIn(ids)).thenReturn(List.of(entity1, entity2));
        when(mapper.toDomainModel(entity1)).thenReturn(new Zone("ZONA1", true));
        when(mapper.toDomainModel(entity2)).thenReturn(new Zone("ZONA2", false));

        Map<String, Zone> result = adapter.findAllByIds(ids);

        assertEquals(2, result.size());
        assertTrue(result.containsKey("ZONA1"));
        assertTrue(result.containsKey("ZONA2"));
    }

    @Test
    void shouldReturnEmptyMapForNullIds() {
        Map<String, Zone> result = adapter.findAllByIds(null);

        assertTrue(result.isEmpty());
        verify(repository, never()).findAllByIdIn(any());
    }

    @Test
    void shouldReturnEmptyMapForEmptyIds() {
        Map<String, Zone> result = adapter.findAllByIds(Collections.emptySet());

        assertTrue(result.isEmpty());
        verify(repository, never()).findAllByIdIn(any());
    }

    @Test
    void shouldCheckExistsById() {
        when(repository.existsById("ZONA1")).thenReturn(true);

        boolean exists = adapter.existsById("ZONA1");

        assertTrue(exists);
    }
}

