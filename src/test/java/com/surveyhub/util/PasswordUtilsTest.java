package com.surveyhub.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilsTest {

    private static final String PASSWORD =
            "SurveyHub123!";

    @Test
    void shouldHashPassword() {

        String hash = PasswordUtils.hashPassword(PASSWORD);

        assertNotNull(hash);
        assertFalse(hash.isBlank());
        assertNotEquals(PASSWORD, hash);
    }

    @Test
    void shouldVerifyCorrectPassword() {

        String hash = PasswordUtils.hashPassword(PASSWORD);

        assertTrue(
                PasswordUtils.verifyPassword(PASSWORD, hash)
        );
    }

    @Test
    void shouldRejectIncorrectPassword() {

        String hash = PasswordUtils.hashPassword(PASSWORD);

        assertFalse(
                PasswordUtils.verifyPassword(
                        "WrongPassword123", hash
                )
        );
    }

    @Test
    void shouldGenerateDifferentHashesForSamePassword() {

        String firstHash =
                PasswordUtils.hashPassword(PASSWORD);

        String secondHash =
                PasswordUtils.hashPassword(PASSWORD);

        assertNotEquals(firstHash, secondHash);

        assertTrue(
                PasswordUtils.verifyPassword(
                        PASSWORD, firstHash
                )
        );

        assertTrue(
                PasswordUtils.verifyPassword(
                        PASSWORD, secondHash
                )
        );
    }

    @Test
    void shouldRejectNullPasswordDuringHashing() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordUtils.hashPassword(null)
        );
    }

    @Test
    void shouldRejectEmptyPasswordDuringHashing() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordUtils.hashPassword("")
        );
    }

    @Test
    void shouldRejectBlankPasswordDuringHashing() {

        assertThrows(
                IllegalArgumentException.class,
                () -> PasswordUtils.hashPassword("   ")
        );
    }

    @Test
    void shouldRejectNullPasswordDuringVerification() {

        String hash = PasswordUtils.hashPassword(PASSWORD);

        assertFalse(
                PasswordUtils.verifyPassword(null, hash)
        );
    }

    @Test
    void shouldRejectNullHash() {

        assertFalse(
                PasswordUtils.verifyPassword(PASSWORD, null)
        );
    }

    @Test
    void shouldRejectMalformedHash() {

        assertFalse(
                PasswordUtils.verifyPassword(
                        PASSWORD, "invalid_hash"
                )
        );
    }

    @Test
    void shouldRejectInvalidIterationCount() {

        assertFalse(
                PasswordUtils.verifyPassword(
                        PASSWORD, "0$c2FsdA==$aGFzaA=="
                )
        );

        assertFalse(
                PasswordUtils.verifyPassword(
                        PASSWORD, "3000000$c2FsdA==$aGFzaA=="
                )
        );
    }

    @Test
    void shouldRejectInvalidBase64Hash() {

        assertFalse(
                PasswordUtils.verifyPassword(
                        PASSWORD, "600000$%%%$%%%"
                )
        );
    }

    @Test
    void shouldSupportUnicodePasswords() {

        String password = "ПарольSurveyHub123!";

        String hash = PasswordUtils.hashPassword(password);

        assertTrue(
                PasswordUtils.verifyPassword(password, hash)
        );
    }
}