package com.surveyhub.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.surveyhub.util.HttpUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class HomeController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"/".equals(exchange.getRequestURI().getPath())) {
            HttpUtils.sendResponse(exchange, 404,
                    "Page not found", "text/plain");
            return;
        }

        if (!"GET".equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "GET");

            HttpUtils.sendResponse(exchange, 405,
                    "Method not allowed", "text/plain");
            return;
        }

        try (InputStream input = getClass()
                .getResourceAsStream("/static/index.html")) {

            if (input == null) {
                HttpUtils.sendResponse(exchange, 500,
                        "Page could not be loaded", "text/plain");
                return;
            }

            String html = new String(
                    input.readAllBytes(), StandardCharsets.UTF_8);

            HttpUtils.sendResponse(exchange, 200, html, "text/html");
        }
    }
}
