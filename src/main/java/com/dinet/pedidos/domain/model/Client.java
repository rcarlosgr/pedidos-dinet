package com.dinet.pedidos.domain.model;

public class Client {

    private String id;
    private boolean active;

    public Client() {
    }

    public Client(String id, boolean active) {
        this.id = id;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}

