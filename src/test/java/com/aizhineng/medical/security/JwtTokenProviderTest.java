package com.aizhineng.medical.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtTokenProviderTest {

    @Test
    void createsAndValidatesToken() {
        JwtTokenProvider tokenProvider = new JwtTokenProvider(
                "unit-test-secret-with-enough-entropy",
                Duration.ofHours(1));
        UserDetails user = User.withUsername("alice")
                .password("ignored")
                .authorities("ROLE_USER")
                .build();

        String token = tokenProvider.createToken(user);

        assertNotNull(token);
        assertEquals("alice", tokenProvider.getUsername(token));
        assertTrue(tokenProvider.validateToken(token, user));
    }

    @Test
    void rejectsTamperedSignature() {
        JwtTokenProvider tokenProvider = new JwtTokenProvider(
                "unit-test-secret-with-enough-entropy",
                Duration.ofHours(1));
        UserDetails user = User.withUsername("alice")
                .password("ignored")
                .authorities("ROLE_USER")
                .build();
        String token = tokenProvider.createToken(user);
        String[] parts = token.split("\\.");

        String tamperedToken = parts[0] + "." + parts[1] + ".invalid";

        assertFalse(tokenProvider.validateToken(tamperedToken, user));
    }

    @Test
    void rejectsExpiredToken() {
        JwtTokenProvider tokenProvider = new JwtTokenProvider(
                "unit-test-secret-with-enough-entropy",
                Duration.ofMillis(-1_000));
        UserDetails user = User.withUsername("alice")
                .password("ignored")
                .authorities("ROLE_USER")
                .build();

        String token = tokenProvider.createToken(user);

        assertFalse(tokenProvider.validateToken(token, user));
    }
}
