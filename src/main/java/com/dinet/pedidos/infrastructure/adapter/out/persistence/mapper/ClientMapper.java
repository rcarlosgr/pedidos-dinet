package com.dinet.pedidos.infrastructure.adapter.out.persistence.mapper;

import com.dinet.pedidos.domain.model.Client;
import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.ClientJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ClientMapper {

    public Client toDomainModel(ClientJpaEntity entity) {
        return new Client(entity.getId(), entity.isActive());
    }
}

