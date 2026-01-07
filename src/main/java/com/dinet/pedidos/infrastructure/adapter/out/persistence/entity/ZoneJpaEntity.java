package com.dinet.pedidos.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "zonas")
public class ZoneJpaEntity {

    @Id
    private String id;

    @Column(name = "soporte_refrigeracion", nullable = false)
    private boolean supportsRefrigeration;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isSupportsRefrigeration() {
        return supportsRefrigeration;
    }

    public void setSupportsRefrigeration(boolean supportsRefrigeration) {
        this.supportsRefrigeration = supportsRefrigeration;
    }
}

