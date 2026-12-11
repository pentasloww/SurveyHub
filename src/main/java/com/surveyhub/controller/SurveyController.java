package com.surveyhub.controller;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.surveyhub.dto.CreateSurveyRequest;
import com.surveyhub.dto.UpdateSurveyRequest;
import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.SessionService;
import com.surveyhub.service.SurveyService;
import com.surveyhub.util.HttpUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class SurveyController implements HttpHandler {

    private static final int MAX_REQUEST_SIZE = 16_384;

    private static final String SESSION_COOKIE =
            "surveyhub_session";

    private static final String BASE_PATH =
            "/api/surveys";

    private final SurveyService surveyService;
    private final SessionService sessionService;
    private final AuthService authService;

    private final Gson gson = new Gson();

    public SurveyController(
            SurveyService surveyService,
            SessionService sessionService,
            AuthService authService) {

        this.surveyService = surveyService;
        this.sessionService = sessionService;
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange)
            throws IOException {

        exchange.getResponseHeaders().set(
                "Cache-Control", "no-store");

        try {

            Long userId = requireAuthentication(exchange);

            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();

            if (path.equals(BASE_PATH)
                    || path.equals(BASE_PATH + "/")) {

                handleCollection(exchange, method, userId);
                return;
            }

            if (!path.startsWith(BASE_PATH + "/")) {

                sendError(exchange, 404, "Endpoint not found");
                return;
            }

            String remainingPath =
                    path.substring(BASE_PATH.length() + 1);

            String[] parts = remainingPath.split("/", -1);

            Long surveyId = parseSurveyId(parts[0]);

            if (parts.length == 1) {

                handleSurvey(
                        exchange, method, userId, surveyId);

            } else if (parts.length == 2) {

                handlePublication(
                        exchange,
                        method,
                        userId,
                        surveyId,
                        parts[1]
                );

            } else {

                sendError(exchange, 404, "Endpoint not found");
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
                    "Survey database error: " + e.getSQLState());

            sendError(exchange, 500, "Internal server error");

        } finally {

            exchange.close();
        }
    }

    private void handleCollection(
            HttpExchange exchange,
            String method,
            Long userId
    ) throws IOException, SQLException {

        switch (method) {

            case "GET" -> HttpUtils.sendJson(
                    exchange,
                    200,
                    surveyService.getUserSurveys(userId)
            );

            case "POST" -> {

                String json = readRequestBody(exchange);

                if (json == null) {
                    return;
                }

                CreateSurveyRequest request =
                        gson.fromJson(
                                json,
                                CreateSurveyRequest.class
                        );

                HttpUtils.sendJson(
                        exchange,
                        201,
                        surveyService.createSurvey(
                                userId, request)
                );
            }

            default -> methodNotAllowed(
                    exchange, "GET, POST");
        }
    }

    private void handleSurvey(
            HttpExchange exchange,
            String method,
            Long userId,
            Long surveyId
    ) throws IOException, SQLException {

        switch (method) {

            case "GET" -> HttpUtils.sendJson(
                    exchange,
                    200,
                    surveyService.getSurvey(
                            userId, surveyId)
            );

            case "PUT" -> {

                String json = readRequestBody(exchange);

                if (json == null) {
                    return;
                }

                UpdateSurveyRequest request =
                        gson.fromJson(
                                json,
                                UpdateSurveyRequest.class
                        );

                HttpUtils.sendJson(
                        exchange,
                        200,
                        surveyService.updateSurvey(
                                userId, surveyId, request)
                );
            }

            case "DELETE" -> {

                surveyService.deleteSurvey(
                        userId, surveyId);

                HttpUtils.sendJson(
                        exchange,
                        200,
                        Map.of(
                                "message",
                                "Survey successfully deleted"
                        )
                );
            }

            default -> methodNotAllowed(
                    exchange, "GET, PUT, DELETE");
        }
    }

    private void handlePublication(
            HttpExchange exchange,
            String method,
            Long userId,
            Long surveyId,
            String action
    ) throws IOException, SQLException {

        if (!action.equals("publish")
                && !action.equals("unpublish")) {

            sendError(exchange, 404, "Endpoint not found");
            return;
        }

        if (!"POST".equals(method)) {

            methodNotAllowed(exchange, "POST");
            return;
        }

        switch (action) {

            case "publish" -> HttpUtils.sendJson(
                    exchange,
                    200,
                    surveyService.publishSurvey(
                            userId, surveyId)
            );

            case "unpublish" -> HttpUtils.sendJson(
                    exchange,
                    200,
                    surveyService.unpublishSurvey(
                            userId, surveyId)
            );
        }
    }

    private Long requireAuthentication(
            HttpExchange exchange
    ) throws SQLException {

        String token = getSessionToken(exchange);

        Long userId = sessionService.getUserId(token)
                .orElseThrow(() ->
                        new AuthenticationException(
                                "Authentication required"));

        try {

            authService.getCurrentUser(userId);

        } catch (AuthenticationException e) {

            sessionService.invalidateSession(token);
            throw e;
        }

        return userId;
    }

    private String getSessionToken(
            HttpExchange exchange) {

        List<String> cookieHeaders =
                exchange.getRequestHeaders().get("Cookie");

        if (cookieHeaders == null) {
            return null;
        }

        for (String header : cookieHeaders) {

            String[] cookies = header.split(";");

            for (String cookie : cookies) {

                String[] parts =
                        cookie.trim().split("=", 2);

                if (parts.length == 2
                        && SESSION_COOKIE.equals(parts[0])) {

                    return parts[1];
                }
            }
        }

        return null;
    }

    private Long parseSurveyId(String value) {

        try {

            long id = Long.parseLong(value);

            if (id <= 0) {
                throw new NumberFormatException();
            }

            return id;

        } catch (NumberFormatException e) {

            throw new ValidationException(
                    "Invalid survey ID");
        }
    }

    private String readRequestBody(
            HttpExchange exchange
    ) throws IOException {

        byte[] body = exchange.getRequestBody()
                .readNBytes(MAX_REQUEST_SIZE + 1);

        if (body.length > MAX_REQUEST_SIZE) {

            sendError(
                    exchange,
                    413,
                    "Request body is too large"
            );

            return null;
        }

        return new String(
                body, StandardCharsets.UTF_8);
    }

    private void methodNotAllowed(
            HttpExchange exchange,
            String allowedMethods
    ) throws IOException {

        exchange.getResponseHeaders().set(
                "Allow", allowedMethods);

        sendError(exchange, 405, "Method not allowed");
    }

    private void sendError(
            HttpExchange exchange,
            int statusCode,
            String message
    ) throws IOException {

        HttpUtils.sendJson(
                exchange,
                statusCode,
                Map.of("error", message)
        );
    }
}