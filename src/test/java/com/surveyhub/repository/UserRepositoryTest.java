package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.User;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserRepositoryTest {

    private final UserRepository repository = new UserRepository();

    @Test
    void shouldSaveAndFindUser() throws SQLException {
        String unique = UUID.randomUUID().toString().substring(0, 8);

        User user = new User();
        user.setUsername("test_" + unique);
        user.setEmail("test_" + unique + "@example.com");
        user.setPasswordHash("test_hash");

        try {
            User savedUser = repository.save(user);

            assertNotNull(savedUser.getId());
            assertNotNull(savedUser.getCreatedAt());

            User foundByEmail = repository
                    .findByEmail(user.getEmail())
                    .orElseThrow();

            assertEquals(savedUser.getId(), foundByEmail.getId());
            assertEquals(user.getUsername(), foundByEmail.getUsername());

            User foundByUsername = repository
                    .findByUsername(user.getUsername())
                    .orElseThrow();

            assertEquals(savedUser.getId(), foundByUsername.getId());

            User foundById = repository
                    .findById(savedUser.getId())
                    .orElseThrow();

            assertEquals(user.getEmail(), foundById.getEmail());

        } finally {
            deleteTestUser(user.getEmail());
        }
    }

    @Test
    void shouldReturnEmptyWhenUserDoesNotExist() throws SQLException {
        String email = UUID.randomUUID() + "@example.com";

        assertTrue(repository.findByEmail(email).isEmpty());
    }

    private void deleteTestUser(String email) throws SQLException {
        String sql = "DELETE FROM users WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);
            statement.executeUpdate();
        }
    }
}