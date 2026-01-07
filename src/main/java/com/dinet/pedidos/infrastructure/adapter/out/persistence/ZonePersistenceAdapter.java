package com.dinet.pedidos.infrastructure.adapter.out.persistence;

import com.dinet.pedidos.domain.model.Zone;
import com.dinet.pedidos.domain.port.out.ZoneRepository;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper.ZoneMapper;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.repository.ZoneSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class ZonePersistenceAdapter implements ZoneRepository {

    private final ZoneSpringDataRepository repository;
    private final ZoneMapper mapper;

    public ZonePersistenceAdapter(ZoneSpringDataRepository repository, ZoneMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Map<String, Zone> findAllByIds(Set<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return repository.findAllByIdIn(ids).stream()
                .map(mapper::toDomainModel)
                .collect(Collectors.toMap(Zone::getId, z -> z));
    }

    @Override
    public boolean existsById(String id) {
        return repository.existsById(id);
    }
}

