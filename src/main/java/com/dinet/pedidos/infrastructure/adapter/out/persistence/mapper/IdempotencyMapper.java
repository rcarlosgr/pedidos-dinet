package com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper;

import com.dinet.pedidos.domain.model.IdempotencyRecord;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.IdempotencyJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class IdempotencyMapper {

    public IdempotencyJpaEntity toJpaEntity(IdempotencyRecord record) {
        IdempotencyJpaEntity entity = new IdempotencyJpaEntity();
        entity.setId(record.getId());
        entity.setIdempotencyKey(record.getIdempotencyKey());
        entity.setFileHash(record.getFileHash());
        entity.setCreatedAt(record.getCreatedAt());
        return entity;
    }
}

