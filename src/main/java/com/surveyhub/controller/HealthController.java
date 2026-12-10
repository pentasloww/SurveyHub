package com.surveyhub.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.surveyhub.util.HttpUtils;

import java.io.IOException;
import java.util.Map;

public class HealthController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "GET");

            HttpUtils.sendJson(
                    exchange,
                    405,
                    Map.of("error", "Method not allowed")
            );
            return;
        }

        HttpUtils.sendJson(
                exchange,
                200,
                Map.of("status", "UP")
        );
    }
}
