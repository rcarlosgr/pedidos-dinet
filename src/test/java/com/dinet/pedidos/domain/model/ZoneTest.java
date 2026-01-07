package com.dinet.pedidos.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ZoneTest {

    @Test
    void shouldCreateZoneWithDefaultConstructor() {
        Zone zone = new Zone();

        assertNull(zone.getId());
        assertFalse(zone.isSupportsRefrigeration());
    }

    @Test
    void shouldCreateZoneWithConstructor() {
        Zone zone = new Zone("ZONA1", true);

        assertEquals("ZONA1", zone.getId());
        assertTrue(zone.isSupportsRefrigeration());
    }

    @Test
    void shouldSetAndGetFields() {
        Zone zone = new Zone();
        zone.setId("ZONA2");
        zone.setSupportsRefrigeration(false);

        assertEquals("ZONA2", zone.getId());
        assertFalse(zone.isSupportsRefrigeration());
    }

    @Test
    void shouldCreateZoneWithoutRefrigeration() {
        Zone zone = new Zone("ZONA3", false);

        assertEquals("ZONA3", zone.getId());
        assertFalse(zone.isSupportsRefrigeration());
    }
}

