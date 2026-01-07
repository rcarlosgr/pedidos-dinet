package com.dinet.pedidos.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class HashServiceTest {

    private HashService hashService;

    @BeforeEach
    void setUp() {
        hashService = new HashService();
    }

    @Test
    void shouldCalculateSha256Hash() throws IOException {
        String content = "Hello, World!";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        HashService.HashResult result = hashService.calculateSha256(inputStream);

        assertNotNull(result.hash());
        assertEquals(64, result.hash().length());
        assertArrayEquals(content.getBytes(StandardCharsets.UTF_8), result.content());
    }

    @Test
    void shouldProduceSameHashForSameContent() throws IOException {
        String content = "Test content for hashing";

        HashService.HashResult result1 = hashService.calculateSha256(
                new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));
        HashService.HashResult result2 = hashService.calculateSha256(
                new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8)));

        assertEquals(result1.hash(), result2.hash());
    }

    @Test
    void shouldProduceDifferentHashForDifferentContent() throws IOException {
        String content1 = "Content A";
        String content2 = "Content B";

        HashService.HashResult result1 = hashService.calculateSha256(
                new ByteArrayInputStream(content1.getBytes(StandardCharsets.UTF_8)));
        HashService.HashResult result2 = hashService.calculateSha256(
                new ByteArrayInputStream(content2.getBytes(StandardCharsets.UTF_8)));

        assertNotEquals(result1.hash(), result2.hash());
    }

    @Test
    void shouldHandleEmptyContent() throws IOException {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(new byte[0]);

        HashService.HashResult result = hashService.calculateSha256(inputStream);

        assertNotNull(result.hash());
        assertEquals(64, result.hash().length());
        assertEquals(0, result.content().length);
    }

    @Test
    void shouldConvertToInputStream() throws IOException {
        byte[] content = "Test".getBytes(StandardCharsets.UTF_8);

        var inputStream = hashService.toInputStream(content);
        byte[] read = inputStream.readAllBytes();

        assertArrayEquals(content, read);
    }

    @Test
    void shouldProduceHexLowercase() throws IOException {
        String content = "abc";
        ByteArrayInputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        HashService.HashResult result = hashService.calculateSha256(inputStream);

        assertEquals(result.hash(), result.hash().toLowerCase());
    }
}

