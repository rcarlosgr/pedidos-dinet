package com.dinet.pedidos.infrastructure.adapter.out.persistence;

import com.dinet.pedidos.domain.model.Client;
import com.dinet.pedidos.domain.port.out.ClientRepository;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper.ClientMapper;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.repository.ClientSpringDataRepository;
import org.springframework.stereotype.Repository;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class ClientPersistenceAdapter implements ClientRepository {

    private final ClientSpringDataRepository repository;
    private final ClientMapper mapper;

    public ClientPersistenceAdapter(ClientSpringDataRepository repository, ClientMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public Map<String, Client> findAllByIds(Set<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyMap();
        }
        return repository.findAllByIdIn(ids).stream()
                .map(mapper::toDomainModel)
                .collect(Collectors.toMap(Client::getId, c -> c));
    }

    @Override
    public boolean existsById(String id) {
        return repository.existsById(id);
    }
}

