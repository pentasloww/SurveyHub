package com.surveyhub.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.surveyhub.util.HttpUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class StaticFileController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "GET");

            HttpUtils.sendResponse(exchange, 405,
                    "Method not allowed", "text/plain");
            return;
        }

        String path = exchange.getRequestURI().getPath();

        if (!path.matches("/static/[a-zA-Z0-9_-]+\\.(html|css|js|svg)")) {
            HttpUtils.sendResponse(exchange, 404,
                    "File not found", "text/plain");
            return;
        }

        try (InputStream input = getClass()
                .getResourceAsStream(path)) {

            if (input == null) {
                HttpUtils.sendResponse(exchange, 404,
                        "File not found", "text/plain");
                return;
            }

            String content = new String(
                    input.readAllBytes(),
                    StandardCharsets.UTF_8
            );

            HttpUtils.sendResponse(
                    exchange,
                    200,
                    content,
                    getContentType(path)
            );
        }
    }

    private String getContentType(String path) {

        if (path.endsWith(".html")) {
            return "text/html";
        }

        if (path.endsWith(".css")) {
            return "text/css";
        }

        if (path.endsWith(".js")) {
            return "application/javascript";
        }

        if (path.endsWith(".svg")) {
            return "image/svg+xml";
        }

        return "text/plain";
    }
}