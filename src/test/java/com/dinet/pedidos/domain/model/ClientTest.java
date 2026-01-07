package com.dinet.pedidos.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientTest {

    @Test
    void shouldCreateClientWithDefaultConstructor() {
        Client client = new Client();

        assertNull(client.getId());
        assertFalse(client.isActive());
    }

    @Test
    void shouldCreateClientWithConstructor() {
        Client client = new Client("CLI-123", true);

        assertEquals("CLI-123", client.getId());
        assertTrue(client.isActive());
    }

    @Test
    void shouldSetAndGetFields() {
        Client client = new Client();
        client.setId("CLI-456");
        client.setActive(true);

        assertEquals("CLI-456", client.getId());
        assertTrue(client.isActive());
    }

    @Test
    void shouldCreateInactiveClient() {
        Client client = new Client("CLI-789", false);

        assertEquals("CLI-789", client.getId());
        assertFalse(client.isActive());
    }
}

