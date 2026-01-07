package com.dinet.pedidos.domain.model;

public class Zone {

    private String id;
    private boolean supportsRefrigeration;

    public Zone() {
    }

    public Zone(String id, boolean supportsRefrigeration) {
        this.id = id;
        this.supportsRefrigeration = supportsRefrigeration;
    }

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

