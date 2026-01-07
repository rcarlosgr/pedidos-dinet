package com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper;

import com.dinet.pedidos.domain.model.Zone;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.ZoneJpaEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ZoneMapperTest {

    private ZoneMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ZoneMapper();
    }

    @Test
    void shouldMapJpaEntityToDomain() {
        ZoneJpaEntity entity = new ZoneJpaEntity();
        entity.setId("ZONA1");
        entity.setSupportsRefrigeration(true);

        Zone zone = mapper.toDomainModel(entity);

        assertEquals("ZONA1", zone.getId());
        assertTrue(zone.isSupportsRefrigeration());
    }

    @Test
    void shouldMapZoneWithoutRefrigeration() {
        ZoneJpaEntity entity = new ZoneJpaEntity();
        entity.setId("ZONA3");
        entity.setSupportsRefrigeration(false);

        Zone zone = mapper.toDomainModel(entity);

        assertEquals("ZONA3", zone.getId());
        assertFalse(zone.isSupportsRefrigeration());
    }
}

