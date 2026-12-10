package com.surveyhub.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.surveyhub.util.HttpUtils;

import java.io.IOException;

public class HealthController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!"GET".equals(exchange.getRequestMethod())) {
            exchange.getResponseHeaders().set("Allow", "GET");

            HttpUtils.sendResponse(
                    exchange,
                    405,
                    "{\"error\":\"Method not allowed\"}",
                    "application/json"
            );
            return;
        }

        HttpUtils.sendResponse(
                exchange,
                200,
                "{\"status\":\"UP\"}",
                "application/json"
        );
    }
}
