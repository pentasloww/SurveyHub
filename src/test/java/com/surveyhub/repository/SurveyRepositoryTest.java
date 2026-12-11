package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Survey;
import com.surveyhub.model.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SurveyRepositoryTest {

    private final SurveyRepository surveyRepository =
            new SurveyRepository();

    private final UserRepository userRepository =
            new UserRepository();

    private User testUser;

    @BeforeEach
    void setUp() throws SQLException {
        String unique = UUID.randomUUID()
                .toString().substring(0, 8);

        testUser = new User();
        testUser.setUsername("test_" + unique);
        testUser.setEmail("test_" + unique + "@example.com");
        testUser.setPasswordHash("test_hash");

        testUser = userRepository.save(testUser);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (testUser == null || testUser.getId() == null) {
            return;
        }

        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, testUser.getId());
            statement.executeUpdate();
        }
    }

    @Test
    void shouldSaveSurvey() throws SQLException {
        Survey survey = createSurvey();

        assertNotNull(survey.getId());
        assertNotNull(survey.getCreatedAt());
        assertEquals(testUser.getId(), survey.getUserId());
        assertFalse(survey.isPublished());
    }

    @Test
    void shouldFindSurveyById() throws SQLException {
        Survey survey = createSurvey();

        Survey found = surveyRepository
                .findById(survey.getId())
                .orElseThrow();

        assertEquals(survey.getId(), found.getId());
        assertEquals(survey.getTitle(), found.getTitle());
        assertEquals(survey.getDescription(),
                found.getDescription());
    }

    @Test
    void shouldFindSurveysByUserId() throws SQLException {
        Survey first = createSurvey();
        Survey second = createSurvey();

        List<Survey> surveys = surveyRepository
                .findByUserId(testUser.getId());

        assertEquals(2, surveys.size());
        assertEquals(second.getId(), surveys.get(0).getId());
        assertEquals(first.getId(), surveys.get(1).getId());
    }

    @Test
    void shouldFindSurveyByShareToken() throws SQLException {
        Survey survey = createSurvey();

        Survey found = surveyRepository
                .findByShareToken(survey.getShareToken())
                .orElseThrow();

        assertEquals(survey.getId(), found.getId());
    }

    @Test
    void shouldUpdateSurvey() throws SQLException {
        Survey survey = createSurvey();

        survey.setTitle("Updated survey");
        survey.setDescription("Updated description");

        assertTrue(surveyRepository.update(survey));

        Survey updated = surveyRepository
                .findById(survey.getId())
                .orElseThrow();

        assertEquals("Updated survey", updated.getTitle());
        assertEquals("Updated description",
                updated.getDescription());
    }

    @Test
    void shouldPublishAndUnpublishSurvey()
            throws SQLException {

        Survey survey = createSurvey();

        assertTrue(surveyRepository.updatePublishedStatus(
                survey.getId(), testUser.getId(), true
        ));

        assertTrue(surveyRepository
                .findById(survey.getId())
                .orElseThrow()
                .isPublished());

        assertTrue(surveyRepository.updatePublishedStatus(
                survey.getId(), testUser.getId(), false
        ));

        assertFalse(surveyRepository
                .findById(survey.getId())
                .orElseThrow()
                .isPublished());
    }

    @Test
    void shouldDeleteSurvey() throws SQLException {
        Survey survey = createSurvey();

        assertTrue(surveyRepository.delete(
                survey.getId(), testUser.getId()
        ));

        assertTrue(surveyRepository
                .findById(survey.getId())
                .isEmpty());
    }

    @Test
    void shouldReturnEmptyForUnknownShareToken()
            throws SQLException {

        assertTrue(surveyRepository
                .findByShareToken(UUID.randomUUID().toString())
                .isEmpty());
    }

    @Test
    void shouldRejectOperationsWithWrongOwnerId()
            throws SQLException {

        Survey survey = createSurvey();

        Long wrongUserId = -1L;

        survey.setUserId(wrongUserId);
        survey.setTitle("Unauthorized update");

        assertFalse(surveyRepository.update(survey));

        assertFalse(surveyRepository.updatePublishedStatus(
                survey.getId(), wrongUserId, true
        ));

        assertFalse(surveyRepository.delete(
                survey.getId(), wrongUserId
        ));

        Survey unchanged = surveyRepository
                .findById(survey.getId())
                .orElseThrow();

        assertEquals("Test survey", unchanged.getTitle());
        assertEquals(testUser.getId(), unchanged.getUserId());
        assertFalse(unchanged.isPublished());
    }

    private Survey createSurvey() throws SQLException {
        Survey survey = new Survey();

        survey.setUserId(testUser.getId());
        survey.setTitle("Test survey");
        survey.setDescription("Test description");
        survey.setShareToken(UUID.randomUUID().toString());
        survey.setPublished(false);

        return surveyRepository.save(survey);
    }
}