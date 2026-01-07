package com.dinet.pedidos.domain.port.out;

import com.dinet.pedidos.domain.model.Client;

import java.util.Map;
import java.util.Set;

public interface ClientRepository {

    Map<String, Client> findAllByIds(Set<String> ids);

    boolean existsById(String id);
}

