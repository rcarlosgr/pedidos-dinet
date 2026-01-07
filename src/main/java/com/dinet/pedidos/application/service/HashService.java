package com.dinet.pedidos.application.service;

import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class HashService {

    private static final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();

    public record HashResult(String hash, byte[] content) {}

    public HashResult calculateSha256(InputStream inputStream) throws IOException {
        byte[] content = inputStream.readAllBytes();

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(content);
            String hash = bytesToHex(hashBytes);
            return new HashResult(hash, content);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    public InputStream toInputStream(byte[] content) {
        return new ByteArrayInputStream(content);
    }

    private String bytesToHex(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hexChars[i * 2] = HEX_ARRAY[v >>> 4];
            hexChars[i * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars);
    }
}

