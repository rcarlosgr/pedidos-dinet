package com.dinet.pedidos.domain.port.in;

import com.dinet.pedidos.domain.model.UploadResult;

import java.io.InputStream;

public interface OrderUploadUseCase {

    UploadResult uploadOrders(InputStream csvFile, String idempotencyKey);
}

