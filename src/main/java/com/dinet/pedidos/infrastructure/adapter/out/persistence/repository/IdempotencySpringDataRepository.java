package com.dinet.pedidos.infrastructure.adapter.out.persistence.repository;

import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.IdempotencyJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IdempotencySpringDataRepository extends JpaRepository<IdempotencyJpaEntity, UUID> {

    boolean existsByIdempotencyKeyAndFileHash(String idempotencyKey, String fileHash);
}

