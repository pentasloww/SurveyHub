package com.surveyhub.service;

import com.surveyhub.model.Session;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SessionServiceTest {

    private SessionService sessionService;
    private Clock clock;

    private static final Long USER_ID = 1L;

    private static final Instant START_TIME =
            Instant.parse("2026-12-11T12:00:00Z");

    @BeforeEach
    void setUp() {
        clock = mock(Clock.class);

        when(clock.instant()).thenReturn(START_TIME);

        sessionService = new SessionService(clock);
    }

    @Test
    void shouldCreateSession() {
        Session session = sessionService.createSession(USER_ID);

        assertNotNull(session);
        assertNotNull(session.getToken());
        assertFalse(session.getToken().isBlank());
        assertEquals(USER_ID, session.getUserId());
    }

    @Test
    void shouldSetCorrectCreationTime() {
        Session session = sessionService.createSession(USER_ID);

        assertEquals(START_TIME, session.getCreatedAt());
    }

    @Test
    void shouldSetCorrectExpirationTime() {
        Session session = sessionService.createSession(USER_ID);

        assertEquals(
                START_TIME.plus(Duration.ofHours(24)),
                session.getExpiresAt()
        );
    }

    @Test
    void shouldGenerateSecureTokenFormat() {
        Session session = sessionService.createSession(USER_ID);

        String token = session.getToken();

        assertEquals(43, token.length());
        assertTrue(token.matches("[A-Za-z0-9_-]+"));

        byte[] decoded = Base64.getUrlDecoder().decode(token);

        assertEquals(32, decoded.length);
    }

    @Test
    void shouldGenerateUniqueTokens() {
        Session first = sessionService.createSession(USER_ID);
        Session second = sessionService.createSession(USER_ID);

        assertNotEquals(first.getToken(), second.getToken());
    }

    @Test
    void shouldFindExistingSession() {
        Session session = sessionService.createSession(USER_ID);

        assertEquals(
                session,
                sessionService.findSession(session.getToken())
                        .orElseThrow()
        );
    }

    @Test
    void shouldReturnUserIdByToken() {
        Session session = sessionService.createSession(USER_ID);

        assertEquals(
                USER_ID,
                sessionService.getUserId(session.getToken())
                        .orElseThrow()
        );
    }

    @Test
    void shouldReturnEmptyForUnknownToken() {
        assertTrue(
                sessionService.findSession("unknown-token").isEmpty()
        );
    }

    @Test
    void shouldReturnEmptyForNullToken() {
        assertTrue(sessionService.findSession(null).isEmpty());
    }

    @Test
    void shouldReturnEmptyForBlankToken() {
        assertTrue(sessionService.findSession("   ").isEmpty());
    }

    @Test
    void shouldInvalidateSession() {
        Session session = sessionService.createSession(USER_ID);

        assertTrue(
                sessionService.invalidateSession(session.getToken())
        );

        assertTrue(
                sessionService.findSession(session.getToken()).isEmpty()
        );
    }

    @Test
    void shouldReturnFalseWhenInvalidatingUnknownSession() {
        assertFalse(
                sessionService.invalidateSession("unknown-token")
        );
    }

    @Test
    void shouldRejectInvalidUserIds() {
        assertThrows(
                IllegalArgumentException.class,
                () -> sessionService.createSession(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> sessionService.createSession(0L)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> sessionService.createSession(-1L)
        );
    }

    @Test
    void shouldKeepSessionsIndependent() {
        Session first = sessionService.createSession(1L);
        Session second = sessionService.createSession(2L);

        sessionService.invalidateSession(first.getToken());

        assertTrue(
                sessionService.findSession(first.getToken()).isEmpty()
        );

        assertEquals(
                2L,
                sessionService.getUserId(second.getToken())
                        .orElseThrow()
        );
    }

    @Test
    void shouldRejectExpiredSession() {
        Session session = sessionService.createSession(USER_ID);

        when(clock.instant()).thenReturn(
                START_TIME.plus(Duration.ofHours(25))
        );

        assertTrue(
                sessionService.findSession(session.getToken()).isEmpty()
        );
    }

    @Test
    void shouldExpireSessionAtExactExpirationTime() {
        Session session = sessionService.createSession(USER_ID);

        when(clock.instant()).thenReturn(
                session.getExpiresAt()
        );

        assertTrue(
                sessionService.findSession(session.getToken()).isEmpty()
        );
    }

    @Test
    void shouldAcceptSessionBeforeExpiration() {
        Session session = sessionService.createSession(USER_ID);

        when(clock.instant()).thenReturn(
                session.getExpiresAt().minusSeconds(1)
        );

        assertTrue(
                sessionService.findSession(session.getToken()).isPresent()
        );
    }

    @Test
    void shouldRemoveExpiredSessions() {
        Session expired = sessionService.createSession(1L);

        when(clock.instant()).thenReturn(
                START_TIME.plus(Duration.ofHours(12))
        );

        Session active = sessionService.createSession(2L);

        when(clock.instant()).thenReturn(
                START_TIME.plus(Duration.ofHours(25))
        );

        sessionService.removeExpiredSessions();

        assertFalse(
                sessionService.invalidateSession(expired.getToken())
        );

        assertTrue(
                sessionService.findSession(active.getToken()).isPresent()
        );
    }
}