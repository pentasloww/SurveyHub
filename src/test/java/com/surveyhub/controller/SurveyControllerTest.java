package com.surveyhub.controller;

import com.google.gson.Gson;
import com.surveyhub.dto.CreateSurveyRequest;
import com.surveyhub.dto.UpdateSurveyRequest;
import com.surveyhub.dto.SurveyResponse;
import com.surveyhub.dto.UserResponse;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.SessionService;
import com.surveyhub.service.SurveyService;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SurveyControllerTest {

    private HttpServer server;
    private HttpClient client;

    private SurveyService surveyService;
    private SessionService sessionService;
    private AuthService authService;

    private String baseUrl;
    private String sessionToken;

    private final Gson gson = new Gson();

    private static final Long USER_ID = 1L;
    private static final Long SURVEY_ID = 10L;

    @BeforeEach
    void setUp() throws Exception {

        surveyService = mock(SurveyService.class);
        authService = mock(AuthService.class);

        sessionService = new SessionService();

        sessionToken = sessionService
                .createSession(USER_ID)
                .getToken();

        when(authService.getCurrentUser(USER_ID))
                .thenReturn(new UserResponse(
                        USER_ID,
                        "test_user",
                        "test@example.com"
                ));

        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0),
                0
        );

        server.createContext(
                "/api/surveys",
                new SurveyController(
                        surveyService,
                        sessionService,
                        authService
                )
        );

        server.start();

        baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();

        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() {

        if (server != null) {
            server.stop(0);
        }

        if (client != null) {
            client.close();
        }
    }

    private SurveyResponse createSurveyResponse(
            boolean published) {

        return new SurveyResponse(
                SURVEY_ID,
                "Test survey",
                "Test description",
                "test-share-token",
                published,
                "2026-12-12T10:00:00",
                0
        );
    }

    private HttpResponse<String> sendRequest(
            String method,
            String path,
            String body,
            boolean authenticated
    ) throws Exception {

        HttpRequest.Builder builder =
                HttpRequest.newBuilder()
                        .uri(URI.create(baseUrl + path));

        if (authenticated) {

            builder.header(
                    "Cookie",
                    "surveyhub_session=" + sessionToken
            );
        }

        if (body != null) {

            builder.header(
                    "Content-Type",
                    "application/json"
            );

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(body)
            );

        } else {

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.noBody()
            );
        }

        return client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }

    @Test
    void shouldRejectUnauthenticatedRequest()
            throws Exception {

        HttpResponse<String> response = sendRequest(
                "GET", "/api/surveys", null, false
        );

        assertEquals(401, response.statusCode());

        assertTrue(response.body()
                .contains("Authentication required"));

        verifyNoInteractions(surveyService);
    }

    @Test
    void shouldRejectInvalidatedSession()
            throws Exception {

        sessionService.invalidateSession(sessionToken);

        HttpResponse<String> response = sendRequest(
                "GET", "/api/surveys", null, true
        );

        assertEquals(401, response.statusCode());

        verifyNoInteractions(surveyService);
    }

    @Test
    void shouldReturnUserSurveys() throws Exception {

        when(surveyService.getUserSurveys(USER_ID))
                .thenReturn(List.of(
                        createSurveyResponse(false)
                ));

        HttpResponse<String> response = sendRequest(
                "GET", "/api/surveys", null, true
        );

        assertEquals(200, response.statusCode());

        SurveyResponse[] surveys = gson.fromJson(
                response.body(),
                SurveyResponse[].class
        );

        assertEquals(1, surveys.length);
        assertEquals(SURVEY_ID, surveys[0].getId());
        assertEquals("Test survey", surveys[0].getTitle());

        verify(surveyService).getUserSurveys(USER_ID);
    }

    @Test
    void shouldReturnEmptySurveyList() throws Exception {

        when(surveyService.getUserSurveys(USER_ID))
                .thenReturn(List.of());

        HttpResponse<String> response = sendRequest(
                "GET", "/api/surveys", null, true
        );

        assertEquals(200, response.statusCode());
        assertEquals("[]", response.body());
    }

    @Test
    void shouldCreateSurvey() throws Exception {

        when(surveyService.createSurvey(
                eq(USER_ID),
                any(CreateSurveyRequest.class)))
                .thenReturn(createSurveyResponse(false));

        String body = """
                {
                    "title": "Test survey",
                    "description": "Test description"
                }
                """;

        HttpResponse<String> response = sendRequest(
                "POST", "/api/surveys", body, true
        );

        assertEquals(201, response.statusCode());

        SurveyResponse survey = gson.fromJson(
                response.body(),
                SurveyResponse.class
        );

        assertEquals(SURVEY_ID, survey.getId());
        assertFalse(survey.isPublished());

        verify(surveyService).createSurvey(
                eq(USER_ID),
                argThat(request ->
                        "Test survey".equals(request.getTitle())
                                && "Test description".equals(
                                request.getDescription()))
        );
    }

    @Test
    void shouldIgnoreUserIdFromRequest()
            throws Exception {

        when(surveyService.createSurvey(
                eq(USER_ID),
                any(CreateSurveyRequest.class)))
                .thenReturn(createSurveyResponse(false));

        String body = """
                {
                    "title": "Test survey",
                    "userId": 999
                }
                """;

        HttpResponse<String> response = sendRequest(
                "POST", "/api/surveys", body, true
        );

        assertEquals(201, response.statusCode());

        verify(surveyService).createSurvey(
                eq(USER_ID),
                any(CreateSurveyRequest.class)
        );
    }

    @Test
    void shouldRejectInvalidSurveyData()
            throws Exception {

        when(surveyService.createSurvey(
                eq(USER_ID),
                any(CreateSurveyRequest.class)))
                .thenThrow(new ValidationException(
                        "Survey title is required"
                ));

        HttpResponse<String> response = sendRequest(
                "POST",
                "/api/surveys",
                "{\"title\":\"\"}",
                true
        );

        assertEquals(400, response.statusCode());

        assertTrue(response.body()
                .contains("Survey title is required"));
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        HttpResponse<String> response = sendRequest(
                "POST",
                "/api/surveys",
                "{\"title\":",
                true
        );

        assertEquals(400, response.statusCode());

        assertTrue(response.body()
                .contains("Invalid JSON"));

        verifyNoInteractions(surveyService);
    }

    @Test
    void shouldReturnSurveyById() throws Exception {

        when(surveyService.getSurvey(USER_ID, SURVEY_ID))
                .thenReturn(createSurveyResponse(false));

        HttpResponse<String> response = sendRequest(
                "GET", "/api/surveys/10", null, true
        );

        assertEquals(200, response.statusCode());

        SurveyResponse survey = gson.fromJson(
                response.body(),
                SurveyResponse.class
        );

        assertEquals(SURVEY_ID, survey.getId());

        verify(surveyService)
                .getSurvey(USER_ID, SURVEY_ID);
    }

    @Test
    void shouldReturnNotFoundForUnknownSurvey()
            throws Exception {

        when(surveyService.getSurvey(USER_ID, SURVEY_ID))
                .thenThrow(new SurveyNotFoundException(
                        "Survey not found"
                ));

        HttpResponse<String> response = sendRequest(
                "GET", "/api/surveys/10", null, true
        );

        assertEquals(404, response.statusCode());

        assertTrue(response.body()
                .contains("Survey not found"));
    }

    @Test
    void shouldRejectInvalidSurveyId() throws Exception {

        HttpResponse<String> response = sendRequest(
                "GET", "/api/surveys/abc", null, true
        );

        assertEquals(400, response.statusCode());

        assertTrue(response.body()
                .contains("Invalid survey ID"));

        verifyNoInteractions(surveyService);
    }

    @Test
    void shouldUpdateSurvey() throws Exception {

        SurveyResponse updated = new SurveyResponse(
                SURVEY_ID,
                "Updated survey",
                "Updated description",
                "test-share-token",
                false,
                "2026-12-12T10:00:00",
                0
        );

        when(surveyService.updateSurvey(
                eq(USER_ID),
                eq(SURVEY_ID),
                any(UpdateSurveyRequest.class)))
                .thenReturn(updated);

        String body = """
                {
                    "title": "Updated survey",
                    "description": "Updated description"
                }
                """;

        HttpResponse<String> response = sendRequest(
                "PUT", "/api/surveys/10", body, true
        );

        assertEquals(200, response.statusCode());

        SurveyResponse survey = gson.fromJson(
                response.body(),
                SurveyResponse.class
        );

        assertEquals("Updated survey", survey.getTitle());

        verify(surveyService).updateSurvey(
                eq(USER_ID),
                eq(SURVEY_ID),
                argThat(request ->
                        "Updated survey".equals(
                                request.getTitle())
                                && "Updated description".equals(
                                request.getDescription()))
        );
    }

    @Test
    void shouldDeleteSurvey() throws Exception {

        HttpResponse<String> response = sendRequest(
                "DELETE", "/api/surveys/10", null, true
        );

        assertEquals(200, response.statusCode());

        assertTrue(response.body()
                .contains("Survey successfully deleted"));

        verify(surveyService)
                .deleteSurvey(USER_ID, SURVEY_ID);
    }

    @Test
    void shouldReturnNotFoundWhenDeletionIsRejected()
            throws Exception {

        doThrow(new SurveyNotFoundException(
                "Survey not found"
        )).when(surveyService)
                .deleteSurvey(USER_ID, SURVEY_ID);

        HttpResponse<String> response = sendRequest(
                "DELETE", "/api/surveys/10", null, true
        );

        assertEquals(404, response.statusCode());
    }

    @Test
    void shouldPublishSurvey() throws Exception {

        when(surveyService.publishSurvey(USER_ID, SURVEY_ID))
                .thenReturn(createSurveyResponse(true));

        HttpResponse<String> response = sendRequest(
                "POST",
                "/api/surveys/10/publish",
                null,
                true
        );

        assertEquals(200, response.statusCode());

        SurveyResponse survey = gson.fromJson(
                response.body(),
                SurveyResponse.class
        );

        assertTrue(survey.isPublished());

        verify(surveyService)
                .publishSurvey(USER_ID, SURVEY_ID);
    }

    @Test
    void shouldRejectPublishingEmptySurvey()
            throws Exception {

        when(surveyService.publishSurvey(USER_ID, SURVEY_ID))
                .thenThrow(new ValidationException(
                        "Cannot publish a survey without questions"
                ));

        HttpResponse<String> response = sendRequest(
                "POST",
                "/api/surveys/10/publish",
                null,
                true
        );

        assertEquals(400, response.statusCode());

        assertTrue(response.body().contains(
                "Cannot publish a survey without questions"
        ));
    }

    @Test
    void shouldUnpublishSurvey() throws Exception {

        when(surveyService.unpublishSurvey(USER_ID, SURVEY_ID))
                .thenReturn(createSurveyResponse(false));

        HttpResponse<String> response = sendRequest(
                "POST",
                "/api/surveys/10/unpublish",
                null,
                true
        );

        assertEquals(200, response.statusCode());

        SurveyResponse survey = gson.fromJson(
                response.body(),
                SurveyResponse.class
        );

        assertFalse(survey.isPublished());

        verify(surveyService)
                .unpublishSurvey(USER_ID, SURVEY_ID);
    }

    @Test
    void shouldRejectUnsupportedMethod()
            throws Exception {

        HttpResponse<String> response = sendRequest(
                "PATCH", "/api/surveys", null, true
        );

        assertEquals(405, response.statusCode());

        assertEquals(
                "GET, POST",
                response.headers()
                        .firstValue("Allow")
                        .orElse("")
        );

        verifyNoInteractions(surveyService);
    }

    @Test
    void shouldRejectUnknownEndpoint() throws Exception {

        HttpResponse<String> response = sendRequest(
                "POST",
                "/api/surveys/10/unknown",
                null,
                true
        );

        assertEquals(404, response.statusCode());

        verifyNoInteractions(surveyService);
    }

    @Test
    void shouldRejectOversizedRequest() throws Exception {

        String body = "{\"title\":\""
                + "a".repeat(17_000)
                + "\"}";

        HttpResponse<String> response = sendRequest(
                "POST", "/api/surveys", body, true
        );

        assertEquals(413, response.statusCode());

        verifyNoInteractions(surveyService);
    }

    @Test
    void shouldHandleDatabaseError() throws Exception {

        when(surveyService.getUserSurveys(USER_ID))
                .thenThrow(new SQLException(
                        "Database error"
                ));

        HttpResponse<String> response = sendRequest(
                "GET", "/api/surveys", null, true
        );

        assertEquals(500, response.statusCode());

        assertTrue(response.body()
                .contains("Internal server error"));

        assertFalse(response.body()
                .contains("Database error"));
    }

    @Test
    void shouldReturnJsonContentType() throws Exception {

        when(surveyService.getUserSurveys(USER_ID))
                .thenReturn(List.of());

        HttpResponse<String> response = sendRequest(
                "GET", "/api/surveys", null, true
        );

        assertTrue(
                response.headers()
                        .firstValue("Content-Type")
                        .orElse("")
                        .contains("application/json")
        );

        assertEquals(
                "no-store",
                response.headers()
                        .firstValue("Cache-Control")
                        .orElse("")
        );
    }
}