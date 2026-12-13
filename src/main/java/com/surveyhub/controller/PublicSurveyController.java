package com.surveyhub.controller;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.surveyhub.dto.PublicSurveyResponse;
import com.surveyhub.dto.SubmissionRequest;
import com.surveyhub.dto.SubmissionResponse;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.service.SessionService;
import com.surveyhub.service.AuthService;
import java.util.List;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.service.PublicSurveyService;
import com.surveyhub.service.SubmissionService;
import com.surveyhub.util.HttpUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class PublicSurveyController implements HttpHandler {

    private static final String BASE_PATH =
            "/api/public/surveys/";

    private static final int MAX_BODY_SIZE = 262144;

    private final Gson gson = new Gson();

    private final PublicSurveyService publicSurveyService;

    private final SubmissionService submissionService;

    private final SessionService sessionService;
    private final AuthService authService;

    public PublicSurveyController(PublicSurveyService publicSurveyService) {
        this(publicSurveyService, null, null);
    }

    public PublicSurveyController(
            PublicSurveyService publicSurveyService, SessionService sessionService, AuthService authService
    ) {
        this.publicSurveyService = publicSurveyService;
        this.submissionService = new SubmissionService();
        this.sessionService = sessionService;
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange)
            throws IOException {

        exchange.getResponseHeaders()
                .set("Cache-Control", "no-store");

        try {

            String path = exchange.getRequestURI().getPath();

            if (!path.startsWith(BASE_PATH)) {

                sendError(exchange, 404, "Survey not found");

                return;
            }

            String relativePath =
                    path.substring(BASE_PATH.length());

            String[] parts = relativePath.split("/", -1);

            if (parts.length == 1 && "test-history".equals(parts[0])) {
                if (requireMethod(exchange, "GET")) {
                    HttpUtils.sendJson(exchange, 200, submissionService.getTestHistory(requireUser(exchange)));
                }
                return;
            }
            String shareToken = parts[0];

            if (!shareToken.matches("[a-fA-F0-9]{32}")) {

                sendError(exchange, 404, "Survey not found");

                return;
            }

            if (parts.length == 1) {

                handleSurvey(exchange, shareToken);

            } else if (parts.length == 2
                    && "submit".equals(parts[1])) {

                handleSubmission(exchange, shareToken, false);

            } else if (parts.length == 2 && "test-submit".equals(parts[1])) {
                handleSubmission(exchange, shareToken, true);

            } else if (parts.length == 2 && "result".equals(parts[1])) {
                if (requireMethod(exchange, "GET")) {
                    HttpUtils.sendJson(exchange, 200,
                            submissionService.getTestResult(shareToken, requireUser(exchange)));
                }

            } else {

                sendError(exchange, 404, "Not found");
            }

        } catch (AuthenticationException e) {
            sendError(exchange, 401, e.getMessage());

        } catch (SurveyNotFoundException e) {

            sendError(exchange, 404, e.getMessage());

        } catch (ValidationException e) {

            sendError(exchange, 400, e.getMessage());

        } catch (JsonParseException e) {

            sendError(exchange, 400, "Invalid JSON");

        } catch (SQLException e) {

            System.err.println(
                    "Public survey database error: "
                            + e.getSQLState()
            );

            sendError(
                    exchange,
                    500,
                    "Internal server error"
            );

        } finally {

            exchange.close();
        }
    }

    private void handleSurvey(
            HttpExchange exchange,
            String shareToken
    ) throws IOException, SQLException {

        if (!"GET".equals(exchange.getRequestMethod())) {

            exchange.getResponseHeaders()
                    .set("Allow", "GET");

            sendError(exchange, 405, "Method not allowed");

            return;
        }

        PublicSurveyResponse survey =
                publicSurveyService.getPublishedSurvey(
                        shareToken
                );

        HttpUtils.sendJson(exchange, 200, survey);
    }

    private void handleSubmission(
            HttpExchange exchange,
            String shareToken, boolean testMode
    ) throws IOException, SQLException {

        if (!"POST".equals(exchange.getRequestMethod())) {

            exchange.getResponseHeaders()
                    .set("Allow", "POST");

            sendError(exchange, 405, "Method not allowed");

            return;
        }

        Long userId = testMode ? requireUser(exchange) : null;

        byte[] body = exchange.getRequestBody()
                .readNBytes(MAX_BODY_SIZE + 1);

        if (body.length > MAX_BODY_SIZE) {

            sendError(exchange, 413, "Request body is too large");

            return;
        }

        String json = new String(
                body,
                StandardCharsets.UTF_8
        );

        SubmissionRequest request = gson.fromJson(
                json,
                SubmissionRequest.class
        );

        if (testMode) {
            HttpUtils.sendJson(exchange, 201, submissionService.submitTest(shareToken, userId, request));
            return;
        }

        SubmissionResponse response =
                submissionService.submit(
                        shareToken,
                        request
                );

        HttpUtils.sendJson(exchange, 201, response);
    }

    private boolean requireMethod(HttpExchange exchange, String method) throws IOException {
        if (method.equals(exchange.getRequestMethod())) return true;
        exchange.getResponseHeaders().set("Allow", method);
        sendError(exchange, 405, "Method not allowed");
        return false;
    }

    private Long requireUser(HttpExchange exchange) throws SQLException {
        if (sessionService == null || authService == null) {
            throw new AuthenticationException("Authentication required");
        }
        String token = null;
        List<String> headers = exchange.getRequestHeaders().get("Cookie");
        if (headers != null) {
            for (String header : headers) {
                for (String cookie : header.split(";")) {
                    String[] parts = cookie.trim().split("=", 2);
                    if (parts.length == 2 && "surveyhub_session".equals(parts[0])) {
                        token = parts[1];
                    }
                }
            }
        }
        Long userId = sessionService.getUserId(token).orElseThrow(() ->
                new AuthenticationException("Authentication required"));
        try {
            authService.getCurrentUser(userId);
        } catch (AuthenticationException e) {
            sessionService.invalidateSession(token);
            throw e;
        }
        return userId;
    }

    private void sendError(
            HttpExchange exchange,
            int status,
            String message
    ) throws IOException {

        HttpUtils.sendJson(
                exchange,
                status,
                Map.of("error", message)
        );
    }
}