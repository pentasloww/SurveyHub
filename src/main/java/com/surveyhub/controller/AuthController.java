package com.surveyhub.controller;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.surveyhub.dto.LoginRequest;
import com.surveyhub.dto.RegisterRequest;
import com.surveyhub.dto.UserResponse;
import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.DuplicateUserException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Session;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.SessionService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class AuthController implements HttpHandler {

    private static final int MAX_REQUEST_SIZE = 16_384;

    private static final String SESSION_COOKIE =
            "surveyhub_session";

    private final AuthService authService;
    private final SessionService sessionService;
    private final Gson gson = new Gson();

    public AuthController(
            AuthService authService,
            SessionService sessionService
    ) {
        this.authService = authService;
        this.sessionService = sessionService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();

            switch (path) {

                case "/api/auth/register" -> {
                    if (requireMethod(exchange, "POST")) {
                        handleRegistration(exchange);
                    }
                }

                case "/api/auth/login" -> {
                    if (requireMethod(exchange, "POST")) {
                        handleLogin(exchange);
                    }
                }

                case "/api/auth/logout" -> {
                    if (requireMethod(exchange, "POST")) {
                        handleLogout(exchange);
                    }
                }

                case "/api/auth/me" -> {
                    if (requireMethod(exchange, "GET")) {
                        handleCurrentUser(exchange);
                    }
                }

                default -> sendJson(
                        exchange, 404,
                        Map.of("error", "Endpoint not found")
                );
            }

        } catch (JsonParseException e) {

            sendJson(exchange, 400,
                    Map.of("error", "Invalid JSON"));

        } catch (ValidationException e) {

            sendJson(exchange, 400,
                    Map.of("error", e.getMessage()));

        } catch (DuplicateUserException e) {

            sendJson(exchange, 409,
                    Map.of("error", e.getMessage()));

        } catch (AuthenticationException e) {

            sendJson(exchange, 401,
                    Map.of("error", e.getMessage()));

        } catch (SQLException e) {

            System.err.println(
                    "Authentication database error: "
                            + e.getSQLState()
            );

            sendJson(exchange, 500,
                    Map.of("error", "Internal server error"));

        } finally {
            exchange.close();
        }
    }

    private void handleRegistration(
            HttpExchange exchange
    ) throws IOException, SQLException {

        String json = readRequestBody(exchange);

        if (json == null) {
            return;
        }

        RegisterRequest request = gson.fromJson(
                json, RegisterRequest.class
        );

        UserResponse user = authService.register(request);

        sendJson(exchange, 201, user);
    }

    private void handleLogin(
            HttpExchange exchange
    ) throws IOException, SQLException {

        String json = readRequestBody(exchange);

        if (json == null) {
            return;
        }

        LoginRequest request = gson.fromJson(
                json, LoginRequest.class
        );

        UserResponse user = authService.login(request);

        String previousToken = getSessionToken(exchange);

        sessionService.invalidateSession(previousToken);

        Session session = sessionService.createSession(
                user.getId()
        );

        exchange.getResponseHeaders().add(
                "Set-Cookie",
                SESSION_COOKIE + "=" + session.getToken()
                        + "; Path=/"
                        + "; HttpOnly"
                        + "; SameSite=Lax"
                        + "; Max-Age=86400"
        );

        sendJson(exchange, 200, user);
    }

    private void handleLogout(
            HttpExchange exchange
    ) throws IOException {

        String token = getSessionToken(exchange);

        sessionService.invalidateSession(token);

        clearSessionCookie(exchange);

        sendJson(exchange, 200,
                Map.of("message", "Successfully logged out"));
    }

    private void handleCurrentUser(
            HttpExchange exchange
    ) throws IOException, SQLException {

        String token = getSessionToken(exchange);

        Long userId = sessionService.getUserId(token)
                .orElse(null);

        if (userId == null) {

            clearSessionCookie(exchange);

            throw new AuthenticationException(
                    "Authentication required"
            );
        }

        try {
            UserResponse user = authService.getCurrentUser(userId);

            sendJson(exchange, 200, user);

        } catch (AuthenticationException e) {

            sessionService.invalidateSession(token);

            clearSessionCookie(exchange);

            throw e;
        }
    }

    private void clearSessionCookie(HttpExchange exchange) {

        exchange.getResponseHeaders().add(
                "Set-Cookie",
                SESSION_COOKIE + "="
                        + "; Path=/"
                        + "; HttpOnly"
                        + "; SameSite=Lax"
                        + "; Max-Age=0"
        );
    }

    private String getSessionToken(HttpExchange exchange) {

        List<String> cookieHeaders =
                exchange.getRequestHeaders().get("Cookie");

        if (cookieHeaders == null) {
            return null;
        }

        for (String header : cookieHeaders) {

            String[] cookies = header.split(";");

            for (String cookie : cookies) {

                String[] parts = cookie.trim().split("=", 2);

                if (parts.length == 2
                        && SESSION_COOKIE.equals(parts[0])) {

                    return parts[1];
                }
            }
        }

        return null;
    }

    private boolean requireMethod(
            HttpExchange exchange,
            String method
    ) throws IOException {

        if (!method.equalsIgnoreCase(
                exchange.getRequestMethod())) {

            exchange.getResponseHeaders().set(
                    "Allow", method
            );

            sendJson(exchange, 405,
                    Map.of("error", "Method not allowed"));

            return false;
        }

        return true;
    }

    private String readRequestBody(
            HttpExchange exchange
    ) throws IOException {

        byte[] body = exchange.getRequestBody()
                .readNBytes(MAX_REQUEST_SIZE + 1);

        if (body.length > MAX_REQUEST_SIZE) {

            sendJson(exchange, 413,
                    Map.of("error", "Request body is too large"));

            return null;
        }

        return new String(
                body, StandardCharsets.UTF_8
        );
    }

    private void sendJson(
            HttpExchange exchange,
            int statusCode,
            Object response
    ) throws IOException {

        byte[] bytes = gson.toJson(response)
                .getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
                "Cache-Control", "no-store"
        );

        exchange.sendResponseHeaders(
                statusCode, bytes.length
        );

        exchange.getResponseBody().write(bytes);
    }
}