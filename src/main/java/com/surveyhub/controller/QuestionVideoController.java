package com.surveyhub.controller;

import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionVideo;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.QuestionVideoService;
import com.surveyhub.service.QuestionYoutubeService;
import com.surveyhub.service.SessionService;
import com.surveyhub.util.HttpUtils;
import com.surveyhub.util.VideoValidator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class QuestionVideoController implements HttpHandler {

    private final QuestionVideoService videoService;
    private final QuestionYoutubeService youtubeService = new QuestionYoutubeService();
    private final SessionService sessionService;
    private final AuthService authService;

    public QuestionVideoController(
            QuestionVideoService videoService,
            SessionService sessionService,
            AuthService authService) {
        this.videoService = videoService;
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
                    && "question-video".equals(parts[2])) {
                handleOwner(exchange, parts);
            } else if (parts.length == 6 && "api".equals(parts[1])
                    && "public".equals(parts[2])
                    && "question-video".equals(parts[3])) {
                handlePublic(exchange, parts);
            } else if (parts.length == 5 && "api".equals(parts[1])
                    && "question-youtube".equals(parts[2])) {
                handleYoutubeOwner(exchange, parts);
            } else if (parts.length == 6 && "api".equals(parts[1])
                    && "public".equals(parts[2]) && "question-youtube".equals(parts[3])) {
                handleYoutubePublic(exchange, parts);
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
            System.err.println("Question video database error: " + e.getSQLState());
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
                QuestionVideo video = videoService.getOwnerVideo(userId, surveyId, questionId)
                        .orElseThrow(() -> new SurveyNotFoundException("Video not found"));
                sendVideo(exchange, video);
            }
            case "PUT" -> uploadVideo(exchange, userId, surveyId, questionId);
            case "DELETE" -> {
                videoService.deleteVideo(userId, surveyId, questionId);
                HttpUtils.sendJson(exchange, 200, Map.of("message", "Video deleted"));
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
        QuestionVideo video = videoService.getPublicVideo(token, questionId)
                .orElseThrow(() -> new SurveyNotFoundException("Video not found"));
        sendVideo(exchange, video);
    }

    private void uploadVideo(HttpExchange exchange, Long userId,
                             Long surveyId, Long questionId)
            throws IOException, SQLException {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");

        if (!"video/mp4".equals(contentType)
                && !"video/webm".equals(contentType)) {
            sendError(exchange, 415, "Unsupported video format");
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

        byte[] data = exchange.getRequestBody().readNBytes(VideoValidator.MAX_VIDEO_SIZE + 1);
        if (data.length > VideoValidator.MAX_VIDEO_SIZE) {
            sendError(exchange, 413, "Video exceeds 25 MB");
            return;
        }

        videoService.saveVideo(userId, surveyId, questionId, fileName, contentType, data);
        HttpUtils.sendJson(exchange, 200, Map.of("message", "Video saved"));
    }

    private void sendVideo(HttpExchange exchange, QuestionVideo video) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", video.contentType());
        exchange.getResponseHeaders().set("Content-Disposition", "inline");
        exchange.getResponseHeaders().set("Content-Security-Policy", "default-src 'none'; sandbox");
        byte[] data = video.videoData();
        exchange.sendResponseHeaders(200, data.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(data);
        }
    }

    private void handleYoutubeOwner(HttpExchange exchange, String[] parts)
            throws IOException, SQLException {
        Long userId = authenticate(exchange);
        Long surveyId = parseId(parts[3]);
        Long questionId = parseId(parts[4]);
        switch (exchange.getRequestMethod()) {
            case "GET" -> {
                String id = youtubeService.getOwner(userId, surveyId, questionId)
                        .orElseThrow(() -> new SurveyNotFoundException("YouTube video not found"));
                HttpUtils.sendJson(exchange, 200, Map.of("videoId", id));
            }
            case "PUT" -> {
                byte[] body = exchange.getRequestBody().readNBytes(129);
                if (body.length > 128) {
                    sendError(exchange, 413, "Request body is too large");
                    return;
                }
                String id = new String(body, StandardCharsets.UTF_8);
                youtubeService.save(userId, surveyId, questionId, id);
                HttpUtils.sendJson(exchange, 200, Map.of("message", "YouTube video saved"));
            }
            case "DELETE" -> {
                youtubeService.delete(userId, surveyId, questionId);
                HttpUtils.sendJson(exchange, 200, Map.of("message", "YouTube video deleted"));
            }
            default -> methodNotAllowed(exchange, "GET, PUT, DELETE");
        }
    }

    private void handleYoutubePublic(HttpExchange exchange, String[] parts)
            throws IOException, SQLException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            methodNotAllowed(exchange, "GET");
            return;
        }
        String id = youtubeService.getPublic(parts[4], parseId(parts[5]))
                .orElseThrow(() -> new SurveyNotFoundException("YouTube video not found"));
        HttpUtils.sendJson(exchange, 200, Map.of("videoId", id));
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
