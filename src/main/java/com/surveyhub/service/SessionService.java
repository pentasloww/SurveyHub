package com.surveyhub.service;

import com.surveyhub.model.Session;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class SessionService {

    private static final int TOKEN_LENGTH = 32;

    private static final Duration SESSION_DURATION =
            Duration.ofHours(24);

    private final SecureRandom secureRandom =
            new SecureRandom();

    private final Map<String, Session> sessions =
            new ConcurrentHashMap<>();

    private final Clock clock;

    public SessionService() {
        this(Clock.systemUTC());
    }

    public SessionService(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    public Session createSession(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }

        removeExpiredSessions();

        Instant createdAt = clock.instant();
        Instant expiresAt = createdAt.plus(SESSION_DURATION);

        Session session;

        do {
            String token = generateToken();

            session = new Session(
                    token,
                    userId,
                    createdAt,
                    expiresAt
            );
        } while (sessions.putIfAbsent(
                session.getToken(), session) != null);

        return session;
    }

    public Optional<Session> findSession(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        Session session = sessions.get(token);

        if (session == null) {
            return Optional.empty();
        }

        if (isExpired(session)) {
            sessions.remove(token, session);
            return Optional.empty();
        }

        return Optional.of(session);
    }

    public Optional<Long> getUserId(String token) {
        return findSession(token)
                .map(Session::getUserId);
    }

    public boolean invalidateSession(String token) {
        if (token == null || token.isBlank()) {
            return false;
        }

        return sessions.remove(token) != null;
    }

    public void removeExpiredSessions() {
        sessions.entrySet().removeIf(
                entry -> isExpired(entry.getValue())
        );
    }

    private boolean isExpired(Session session) {
        return !clock.instant().isBefore(
                session.getExpiresAt()
        );
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_LENGTH];

        secureRandom.nextBytes(bytes);

        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);
    }
}