package com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper;

import com.dinet.pedidos.domain.model.Zone;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.ZoneJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ZoneMapper {

    public Zone toDomainModel(ZoneJpaEntity entity) {
        return new Zone(entity.getId(), entity.isSupportsRefrigeration());
    }
}

