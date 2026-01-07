package com.dinet.pedidos.infrastructure.adapter.out.persistence.repository;

import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.ClientJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface ClientSpringDataRepository extends JpaRepository<ClientJpaEntity, String> {

    List<ClientJpaEntity> findAllByIdIn(Set<String> ids);
}

