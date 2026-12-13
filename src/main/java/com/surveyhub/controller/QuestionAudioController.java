package com.surveyhub.controller;

import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionAudio;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.QuestionAudioService;
import com.surveyhub.service.SessionService;
import com.surveyhub.util.HttpUtils;
import com.surveyhub.util.AudioValidator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class QuestionAudioController implements HttpHandler {

    private final QuestionAudioService audioService;
    private final SessionService sessionService;
    private final AuthService authService;

    public QuestionAudioController(
            QuestionAudioService audioService,
            SessionService sessionService,
            AuthService authService) {
        this.audioService = audioService;
        this.sessionService = sessionService;
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");

            String[] parts = exchange.getRequestURI().getPath().split("/", -1);

            if (parts.length == 5 && "api".equals(parts[1])
                    && "question-audio".equals(parts[2])) {
                handleOwner(exchange, parts);
            } else if (parts.length == 6 && "api".equals(parts[1])
                    && "public".equals(parts[2])
                    && "question-audio".equals(parts[3])) {
                handlePublic(exchange, parts);
            } else {
                sendError(exchange, 404, "Endpoint not found");
            }
        } catch (AuthenticationException e) {
            sendError(exchange, 401, e.getMessage());
        } catch (SurveyNotFoundException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (ValidationException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (SQLException e) {
            System.err.println("Question audio database error: " + e.getSQLState());
            sendError(exchange, 500, "Internal server error");
        } finally {
            exchange.close();
        }
    }

    private void handleOwner(HttpExchange exchange, String[] parts)
            throws IOException, SQLException {
        Long userId = authenticate(exchange);
        Long surveyId = parseId(parts[3]);
        Long questionId = parseId(parts[4]);

        switch (exchange.getRequestMethod()) {
            case "GET" -> {
                QuestionAudio audio = audioService.getOwnerAudio(userId, surveyId, questionId)
                        .orElseThrow(() -> new SurveyNotFoundException("Audio not found"));
                sendAudio(exchange, audio);
            }
            case "PUT" -> uploadAudio(exchange, userId, surveyId, questionId);
            case "DELETE" -> {
                audioService.deleteAudio(userId, surveyId, questionId);
                HttpUtils.sendJson(exchange, 200, Map.of("message", "Audio deleted"));
            }
            default -> methodNotAllowed(exchange, "GET, PUT, DELETE");
        }
    }

    private void handlePublic(HttpExchange exchange, String[] parts)
            throws IOException, SQLException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            methodNotAllowed(exchange, "GET");
            return;
        }

        String token = parts[4];
        Long questionId = parseId(parts[5]);
        QuestionAudio audio = audioService.getPublicAudio(token, questionId)
                .orElseThrow(() -> new SurveyNotFoundException("Audio not found"));
        sendAudio(exchange, audio);
    }

    private void uploadAudio(HttpExchange exchange, Long userId,
                             Long surveyId, Long questionId)
            throws IOException, SQLException {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");

        if (!"audio/mpeg".equals(contentType)
                && !"audio/wav".equals(contentType)
                && !"audio/ogg".equals(contentType)) {
            sendError(exchange, 415, "Unsupported audio format");
            return;
        }

        String encodedName = exchange.getRequestHeaders().getFirst("X-File-Name");
        if (encodedName == null || encodedName.isBlank()) {
            throw new ValidationException("Invalid file name");
        }

        String fileName;
        try {
            fileName = URLDecoder.decode(encodedName, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid file name");
        }

        if (fileName.isBlank() || fileName.length() > 255
                || fileName.chars().anyMatch(Character::isISOControl)) {
            throw new ValidationException("Invalid file name");
        }

        byte[] data = exchange.getRequestBody().readNBytes(AudioValidator.MAX_AUDIO_SIZE + 1);
        if (data.length > AudioValidator.MAX_AUDIO_SIZE) {
            sendError(exchange, 413, "Audio exceeds 10 MB");
            return;
        }

        audioService.saveAudio(userId, surveyId, questionId, fileName, contentType, data);
        HttpUtils.sendJson(exchange, 200, Map.of("message", "Audio saved"));
    }

    private void sendAudio(HttpExchange exchange, QuestionAudio audio) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", audio.contentType());
        exchange.getResponseHeaders().set("Content-Disposition", "inline");
        exchange.getResponseHeaders().set("Content-Security-Policy", "default-src 'none'; sandbox");
        byte[] data = audio.audioData();
        exchange.sendResponseHeaders(200, data.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(data);
        }
    }

    private Long authenticate(HttpExchange exchange) throws SQLException {
        Long userId = sessionService.getUserId(getSessionToken(exchange))
                .orElseThrow(() -> new AuthenticationException("Authentication required"));
        authService.getCurrentUser(userId);
        return userId;
    }

    private String getSessionToken(HttpExchange exchange) {
        List<String> headers = exchange.getRequestHeaders().get("Cookie");
        if (headers == null) {
            return null;
        }

        for (String header : headers) {
            for (String cookie : header.split(";")) {
                String[] parts = cookie.trim().split("=", 2);
                if (parts.length == 2 && "surveyhub_session".equals(parts[0])) {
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

    private void methodNotAllowed(HttpExchange exchange, String allowed) throws IOException {
        exchange.getResponseHeaders().set("Allow", allowed);
        sendError(exchange, 405, "Method not allowed");
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        HttpUtils.sendJson(exchange, status, Map.of("error", message));
    }
}
