package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Response;
import com.surveyhub.model.Survey;
import com.surveyhub.model.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ResponseRepositoryTest {

    private final UserRepository userRepository =
            new UserRepository();

    private final SurveyRepository surveyRepository =
            new SurveyRepository();

    private final ResponseRepository responseRepository =
            new ResponseRepository();

    private User testUser;
    private Survey testSurvey;

    @BeforeEach
    void setUp() throws SQLException {

        String uniqueId = UUID.randomUUID()
                .toString().substring(0, 8);

        testUser = new User();
        testUser.setUsername("response_" + uniqueId);
        testUser.setEmail(uniqueId + "@test.com");
        testUser.setPasswordHash("test_password_hash");

        testUser = userRepository.save(testUser);

        testSurvey = createSurvey();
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
    void shouldSaveResponse() throws SQLException {

        Response response = createResponse(testSurvey.getId());

        assertNotNull(response.getId());
        assertEquals(testSurvey.getId(), response.getSurveyId());
        assertNotNull(response.getSubmittedAt());
    }

    @Test
    void shouldFindResponseById() throws SQLException {

        Response saved = createResponse(testSurvey.getId());

        Optional<Response> found =
                responseRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals(saved.getId(), found.get().getId());
        assertEquals(saved.getSurveyId(), found.get().getSurveyId());
        assertEquals(saved.getSubmittedAt(),
                found.get().getSubmittedAt());
    }

    @Test
    void shouldFindResponsesBySurveyId() throws SQLException {

        createResponse(testSurvey.getId());
        createResponse(testSurvey.getId());
        createResponse(testSurvey.getId());

        List<Response> responses =
                responseRepository.findBySurveyId(
                        testSurvey.getId());

        assertEquals(3, responses.size());

        assertTrue(responses.stream().allMatch(
                response -> response.getSurveyId()
                        .equals(testSurvey.getId())
        ));
    }

    @Test
    void shouldReturnResponsesInCorrectOrder()
            throws SQLException {

        Response first = createResponse(testSurvey.getId());
        Response second = createResponse(testSurvey.getId());

        List<Response> responses =
                responseRepository.findBySurveyId(
                        testSurvey.getId());

        assertEquals(2, responses.size());
        assertEquals(second.getId(), responses.get(0).getId());
        assertEquals(first.getId(), responses.get(1).getId());
    }

    @Test
    void shouldCountResponses() throws SQLException {

        createResponse(testSurvey.getId());
        createResponse(testSurvey.getId());
        createResponse(testSurvey.getId());

        long count = responseRepository.countBySurveyId(
                testSurvey.getId());

        assertEquals(3L, count);
    }

    @Test
    void shouldReturnZeroForSurveyWithoutResponses()
            throws SQLException {

        long count = responseRepository.countBySurveyId(
                testSurvey.getId());

        assertEquals(0L, count);
    }

    @Test
    void shouldReturnEmptyListForSurveyWithoutResponses()
            throws SQLException {

        List<Response> responses =
                responseRepository.findBySurveyId(
                        testSurvey.getId());

        assertTrue(responses.isEmpty());
    }

    @Test
    void shouldReturnEmptyForUnknownResponse()
            throws SQLException {

        Optional<Response> response =
                responseRepository.findById(-1L);

        assertTrue(response.isEmpty());
    }

    @Test
    void shouldSeparateResponsesBySurvey()
            throws SQLException {

        Survey anotherSurvey = createSurvey();

        createResponse(testSurvey.getId());
        createResponse(testSurvey.getId());
        createResponse(anotherSurvey.getId());

        assertEquals(2L,
                responseRepository.countBySurveyId(
                        testSurvey.getId()));

        assertEquals(1L,
                responseRepository.countBySurveyId(
                        anotherSurvey.getId()));

        assertEquals(2,
                responseRepository.findBySurveyId(
                        testSurvey.getId()).size());

        assertEquals(1,
                responseRepository.findBySurveyId(
                        anotherSurvey.getId()).size());
    }

    @Test
    void shouldDeleteResponsesWhenSurveyIsDeleted()
            throws SQLException {

        Response response = createResponse(testSurvey.getId());

        assertTrue(surveyRepository.delete(
                testSurvey.getId(), testUser.getId()));

        assertTrue(responseRepository.findById(
                response.getId()).isEmpty());

        assertEquals(0L,
                responseRepository.countBySurveyId(
                        testSurvey.getId()));
    }

    private Survey createSurvey() throws SQLException {

        Survey survey = new Survey();

        survey.setUserId(testUser.getId());
        survey.setTitle("Response test survey");
        survey.setDescription("Integration test");
        survey.setShareToken(UUID.randomUUID().toString());
        survey.setPublished(true);

        return surveyRepository.save(survey);
    }

    private Response createResponse(Long surveyId)
            throws SQLException {

        Response response = new Response();
        response.setSurveyId(surveyId);

        return responseRepository.save(response);
    }
}