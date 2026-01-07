package com.dinet.pedidos.domain.port.out;

import com.dinet.pedidos.domain.model.IdempotencyRecord;

public interface IdempotencyRepository {

    boolean exists(String idempotencyKey, String fileHash);

    void save(IdempotencyRecord record);
}

