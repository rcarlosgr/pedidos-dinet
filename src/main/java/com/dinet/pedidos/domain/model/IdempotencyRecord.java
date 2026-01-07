package com.dinet.pedidos.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class IdempotencyRecord {

    private UUID id;
    private String idempotencyKey;
    private String fileHash;
    private LocalDateTime createdAt;

    public IdempotencyRecord() {
        this.id = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
    }

    public IdempotencyRecord(String idempotencyKey, String fileHash) {
        this();
        this.idempotencyKey = idempotencyKey;
        this.fileHash = fileHash;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getFileHash() {
        return fileHash;
    }

    public void setFileHash(String fileHash) {
        this.fileHash = fileHash;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

