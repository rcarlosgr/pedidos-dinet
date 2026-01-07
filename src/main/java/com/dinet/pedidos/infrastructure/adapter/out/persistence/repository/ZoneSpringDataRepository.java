package com.dinet.pedidos.infrastructure.adapter.out.persistence.repository;

import com.dinet.pedidos.infrastructure.adapter.out.persistence.entity.ZoneJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Set;

public interface ZoneSpringDataRepository extends JpaRepository<ZoneJpaEntity, String> {

    List<ZoneJpaEntity> findAllByIdIn(Set<String> ids);
}

