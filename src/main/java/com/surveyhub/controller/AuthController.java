package com.surveyhub.controller;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.surveyhub.dto.RegisterRequest;
import com.surveyhub.dto.UserResponse;
import com.surveyhub.exception.DuplicateUserException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.service.AuthService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class AuthController implements HttpHandler {

    private static final int MAX_REQUEST_SIZE = 16_384;

    private final AuthService authService;
    private final Gson gson = new Gson();

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();

            if (!"/api/auth/register".equals(path)) {
                sendJson(exchange, 404,
                        Map.of("error", "Endpoint not found"));
                return;
            }

            if (!"POST".equalsIgnoreCase(
                    exchange.getRequestMethod())) {

                exchange.getResponseHeaders().set("Allow", "POST");

                sendJson(exchange, 405,
                        Map.of("error", "Method not allowed"));
                return;
            }

            handleRegistration(exchange);

        } finally {
            exchange.close();
        }
    }

    private void handleRegistration(
            HttpExchange exchange
    ) throws IOException {

        try {
            byte[] body = exchange.getRequestBody()
                    .readNBytes(MAX_REQUEST_SIZE + 1);

            if (body.length > MAX_REQUEST_SIZE) {
                sendJson(exchange, 413,
                        Map.of("error", "Request body is too large"));
                return;
            }

            String json = new String(
                    body, StandardCharsets.UTF_8
            );

            RegisterRequest request = gson.fromJson(
                    json, RegisterRequest.class
            );

            UserResponse user = authService.register(request);

            sendJson(exchange, 201, user);

        } catch (JsonParseException e) {

            sendJson(exchange, 400,
                    Map.of("error", "Invalid JSON"));

        } catch (ValidationException e) {

            sendJson(exchange, 400,
                    Map.of("error", e.getMessage()));

        } catch (DuplicateUserException e) {

            sendJson(exchange, 409,
                    Map.of("error", e.getMessage()));

        } catch (SQLException e) {

            System.err.println(
                    "Registration database error: "
                            + e.getSQLState()
            );

            sendJson(exchange, 500,
                    Map.of("error", "Internal server error"));
        }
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