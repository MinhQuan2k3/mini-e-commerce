package com.miniecommerce.backend.config;

import java.util.Base64;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtConfigTest {

    private final JwtConfig jwtConfig = new JwtConfig();

    @Test
    void shouldRejectSecretShorterThan32Bytes() {
        JwtProperties jwtProperties = new JwtProperties();
        jwtProperties.setSecret(
                Base64.getEncoder().encodeToString(new byte[31])
        );

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> jwtConfig.jwtSecretKey(jwtProperties)
        );

        assertEquals(
                "JWT secret must decode to at least 32 bytes for HS256",
                exception.getMessage()
        );
    }

    @Test
    void shouldAcceptSecretWithExactly32Bytes() {
        JwtProperties jwtProperties = new JwtProperties();
        jwtProperties.setSecret(
                Base64.getEncoder().encodeToString(new byte[32])
        );

        SecretKey secretKey = jwtConfig.jwtSecretKey(jwtProperties);

        assertNotNull(secretKey);
        assertEquals("HmacSHA256", secretKey.getAlgorithm());
    }

    @Test
    void shouldAcceptSecretLongerThan32Bytes() {
        JwtProperties jwtProperties = new JwtProperties();
        jwtProperties.setSecret(
                Base64.getEncoder().encodeToString(new byte[64])
        );

        SecretKey secretKey = jwtConfig.jwtSecretKey(jwtProperties);

        assertNotNull(secretKey);
        assertEquals("HmacSHA256", secretKey.getAlgorithm());
    }
}
