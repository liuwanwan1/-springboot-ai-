package com.aizhineng.medical.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class JwtTokenProvider {

    private final SecretKey secretKey;
    private final long tokenValidityInMilliseconds;

    public JwtTokenProvider(
            @Value("${platform.security.jwt-secret:change-me-development-secret-at-least-32-bytes}") String secret,
            @Value("${platform.security.jwt-expiration:PT2H}") Duration tokenValidity) {
        this.secretKey = Keys.hmacShaKeyFor(
                Objects.requireNonNull(secret, "secret must not be null").getBytes(StandardCharsets.UTF_8));
        this.tokenValidityInMilliseconds = Objects.requireNonNull(tokenValidity, "tokenValidity must not be null")
                .toMillis();
    }

    public String createToken(UserDetails userDetails) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(tokenValidityInMilliseconds);
        List<String> roles = userDetails.getAuthorities().stream()
                .map(Object::toString)
                .toList();

        return Jwts.builder()
                .subject(userDetails.getUsername())
                .claim("roles", roles)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String getUsername(String token) {
        String username = readClaims(token).getSubject();
        if (username != null && !username.isBlank()) {
            return username;
        }
        throw new IllegalArgumentException("JWT subject is missing");
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            String username = getUsername(token);
            return username.equals(userDetails.getUsername()) && !isExpired(token);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    public long getExpiresInSeconds() {
        return tokenValidityInMilliseconds / 1000;
    }

    private boolean isExpired(String token) {
        Date expiration = readClaims(token).getExpiration();
        if (expiration == null) {
            throw new IllegalArgumentException("JWT expiration is missing");
        }
        return expiration.toInstant().isBefore(Instant.now());
    }

    private Claims readClaims(String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("JWT is missing");
        }
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException ex) {
            throw new IllegalArgumentException("JWT is invalid", ex);
        }
    }
}
