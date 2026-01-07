package com.dinet.pedidos.infrastructure.adapter.out.persistence;

import com.dinet.pedidos.domain.model.IdempotencyRecord;
import com.dinet.pedidos.domain.port.out.IdempotencyRepository;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper.IdempotencyMapper;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.repository.IdempotencySpringDataRepository;
import org.springframework.stereotype.Repository;

@Repository
public class IdempotencyPersistenceAdapter implements IdempotencyRepository {

    private final IdempotencySpringDataRepository repository;
    private final IdempotencyMapper mapper;

    public IdempotencyPersistenceAdapter(IdempotencySpringDataRepository repository, IdempotencyMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public boolean exists(String idempotencyKey, String fileHash) {
        return repository.existsByIdempotencyKeyAndFileHash(idempotencyKey, fileHash);
    }

    @Override
    public void save(IdempotencyRecord record) {
        repository.save(mapper.toJpaEntity(record));
    }
}

