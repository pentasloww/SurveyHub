package com.surveyhub.controller;

import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionImage;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.QuestionImageService;
import com.surveyhub.service.SessionService;
import com.surveyhub.util.HttpUtils;
import com.surveyhub.util.ImageValidator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class QuestionImageController implements HttpHandler {

    private final QuestionImageService imageService;
    private final SessionService sessionService;
    private final AuthService authService;

    public QuestionImageController(
            QuestionImageService imageService,
            SessionService sessionService,
            AuthService authService) {
        this.imageService = imageService;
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
                    && "question-images".equals(parts[2])) {
                handleOwner(exchange, parts);
            } else if (parts.length == 6 && "api".equals(parts[1])
                    && "public".equals(parts[2])
                    && "question-images".equals(parts[3])) {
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
            System.err.println("Question image database error: " + e.getSQLState());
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
                QuestionImage image = imageService.getOwnerImage(userId, surveyId, questionId)
                        .orElseThrow(() -> new SurveyNotFoundException("Image not found"));
                sendImage(exchange, image);
            }
            case "PUT" -> uploadImage(exchange, userId, surveyId, questionId);
            case "DELETE" -> {
                imageService.deleteImage(userId, surveyId, questionId);
                HttpUtils.sendJson(exchange, 200, Map.of("message", "Image deleted"));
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
        QuestionImage image = imageService.getPublicImage(token, questionId)
                .orElseThrow(() -> new SurveyNotFoundException("Image not found"));
        sendImage(exchange, image);
    }

    private void uploadImage(HttpExchange exchange, Long userId,
                             Long surveyId, Long questionId)
            throws IOException, SQLException {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");

        if (!"image/jpeg".equals(contentType)
                && !"image/png".equals(contentType)
                && !"image/webp".equals(contentType)) {
            sendError(exchange, 415, "Unsupported image format");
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

        byte[] data = exchange.getRequestBody().readNBytes(ImageValidator.MAX_IMAGE_SIZE + 1);
        if (data.length > ImageValidator.MAX_IMAGE_SIZE) {
            sendError(exchange, 413, "Image exceeds 5 MB");
            return;
        }

        imageService.saveImage(userId, surveyId, questionId, fileName, contentType, data);
        HttpUtils.sendJson(exchange, 200, Map.of("message", "Image saved"));
    }

    private void sendImage(HttpExchange exchange, QuestionImage image) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", image.contentType());
        exchange.getResponseHeaders().set("Content-Disposition", "inline");
        exchange.getResponseHeaders().set("Content-Security-Policy", "default-src 'none'; sandbox");
        byte[] data = image.imageData();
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
