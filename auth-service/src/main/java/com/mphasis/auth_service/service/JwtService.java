package com.mphasis.auth_service.service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import com.mphasis.auth_service.entity.User;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(
            @Value("${app.jwt.secret}") String secret,
            @Value("${app.jwt.expiration-ms}") long expirationMs) {

        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("JWT secret is missing. Set the JWT_SECRET environment variable.");
        }

        String normalizedSecret = secret.replaceAll("\\s", "");
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(normalizedSecret);
        } catch (RuntimeException exception) {
            throw new IllegalStateException(
                    "JWT secret must be a valid Base64-encoded string in the JWT_SECRET environment variable.",
                    exception);
        }

        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT secret must decode to at least 32 bytes for HMAC signing.");
        }

        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
    }

    public String generateToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        List<String> roles = user.getRoles()
                .stream()
                .map(role -> String.valueOf(role.getName()))
                .collect(Collectors.toList());

        return Jwts.builder()
                .subject(user.getEmail())
                .claim("roles", roles)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public long getExpirationMs() {
        return expirationMs;
    }
}