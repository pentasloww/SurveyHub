package com.surveyhub.model;

import java.time.Instant;

public class Session {

    private final String token;
    private final Long userId;
    private final Instant createdAt;
    private final Instant expiresAt;

    public Session(
            String token,
            Long userId,
            Instant createdAt,
            Instant expiresAt
    ) {
        this.token = token;
        this.userId = userId;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public boolean isExpired() {
        return !Instant.now().isBefore(expiresAt);
    }
}