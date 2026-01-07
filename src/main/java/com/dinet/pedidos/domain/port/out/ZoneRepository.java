package com.dinet.pedidos.domain.port.out;

import com.dinet.pedidos.domain.model.Zone;

import java.util.Map;
import java.util.Set;

public interface ZoneRepository {

    Map<String, Zone> findAllByIds(Set<String> ids);

    boolean existsById(String id);
}

