package com.surveyhub.controller;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.surveyhub.dto.QuestionRequest;
import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.QuestionService;
import com.surveyhub.service.SessionService;
import com.surveyhub.util.HttpUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class QuestionController implements HttpHandler {

    private static final int MAX_REQUEST_SIZE = 65_536;

    private final QuestionService questionService;
    private final SessionService sessionService;
    private final AuthService authService;

    private final Gson gson = new Gson();

    public QuestionController(
            QuestionService questionService,
            SessionService sessionService,
            AuthService authService) {

        this.questionService = questionService;
        this.sessionService = sessionService;
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try {
            exchange.getResponseHeaders()
                    .set("Cache-Control", "no-store");

            Long userId = authenticate(exchange);

            String path = exchange.getRequestURI().getPath();

            String[] parts = path.split("/", -1);

            if (parts.length < 4
                    || parts.length > 5
                    || !parts[1].equals("api")
                    || !parts[2].equals("questions")) {

                sendError(exchange, 404, "Endpoint not found");
                return;
            }

            Long surveyId = parseId(parts[3]);

            String method = exchange.getRequestMethod();

            if (parts.length == 4) {

                switch (method) {

                    case "GET" -> HttpUtils.sendJson(
                            exchange,
                            200,
                            questionService.getQuestions(
                                    userId, surveyId)
                    );

                    case "POST" -> {
                        QuestionRequest request =
                                readRequest(exchange);

                        if (request == null) {
                            return;
                        }

                        HttpUtils.sendJson(
                                exchange,
                                201,
                                questionService.createQuestion(
                                        userId,
                                        surveyId,
                                        request)
                        );
                    }

                    default -> methodNotAllowed(
                            exchange, "GET, POST");
                }

                return;
            }

            Long questionId = parseId(parts[4]);

            switch (method) {

                case "GET" -> HttpUtils.sendJson(
                        exchange,
                        200,
                        questionService.getQuestion(
                                userId,
                                surveyId,
                                questionId)
                );

                case "PUT" -> {

                    QuestionRequest request =
                            readRequest(exchange);

                    if (request == null) {
                        return;
                    }

                    HttpUtils.sendJson(
                            exchange,
                            200,
                            questionService.updateQuestion(
                                    userId,
                                    surveyId,
                                    questionId,
                                    request)
                    );
                }

                case "DELETE" -> {

                    questionService.deleteQuestion(
                            userId,
                            surveyId,
                            questionId
                    );

                    HttpUtils.sendJson(
                            exchange,
                            200,
                            Map.of(
                                    "message",
                                    "Question successfully deleted"
                            )
                    );
                }

                default -> methodNotAllowed(
                        exchange, "GET, PUT, DELETE");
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
                    "Question database error: "
                            + e.getSQLState()
            );

            sendError(exchange, 500,
                    "Internal server error");

        } finally {
            exchange.close();
        }
    }

    private Long authenticate(HttpExchange exchange)
            throws SQLException {

        String token = getSessionToken(exchange);

        Long userId = sessionService.getUserId(token)
                .orElseThrow(() ->
                        new AuthenticationException(
                                "Authentication required"));

        authService.getCurrentUser(userId);

        return userId;
    }

    private String getSessionToken(HttpExchange exchange) {

        List<String> headers =
                exchange.getRequestHeaders().get("Cookie");

        if (headers == null) {
            return null;
        }

        for (String header : headers) {

            for (String cookie : header.split(";")) {

                String[] parts =
                        cookie.trim().split("=", 2);

                if (parts.length == 2
                        && "surveyhub_session".equals(parts[0])) {

                    return parts[1];
                }
            }
        }

        return null;
    }

    private Long parseId(String value) {

        try {
            long id = Long.parseLong(value);

            if (id <= 0) {
                throw new NumberFormatException();
            }

            return id;

        } catch (NumberFormatException e) {

            throw new ValidationException("Invalid ID");
        }
    }

    private QuestionRequest readRequest(
            HttpExchange exchange) throws IOException {

        byte[] body = exchange.getRequestBody()
                .readNBytes(MAX_REQUEST_SIZE + 1);

        if (body.length > MAX_REQUEST_SIZE) {

            sendError(exchange, 413,
                    "Request body is too large");

            return null;
        }

        String json = new String(
                body,
                StandardCharsets.UTF_8
        );

        QuestionRequest request = gson.fromJson(
                json,
                QuestionRequest.class
        );

        if (request == null) {

            throw new ValidationException(
                    "Question data is required");
        }

        return request;
    }

    private void methodNotAllowed(
            HttpExchange exchange,
            String allowed) throws IOException {

        exchange.getResponseHeaders()
                .set("Allow", allowed);

        sendError(exchange, 405, "Method not allowed");
    }

    private void sendError(
            HttpExchange exchange,
            int status,
            String message) throws IOException {

        HttpUtils.sendJson(
                exchange,
                status,
                Map.of("error", message)
        );
    }
}