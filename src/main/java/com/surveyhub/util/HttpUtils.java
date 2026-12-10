package com.surveyhub.util;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class HttpUtils {

    private static final Gson gson = new Gson();

    private HttpUtils() {
    }

    public static void sendResponse(HttpExchange exchange,
                                    int statusCode,
                                    String response,
                                    String contentType) throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", contentType + "; charset=UTF-8");

        exchange.sendResponseHeaders(statusCode, bytes.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    public static void sendJson(HttpExchange exchange,
                                int statusCode,
                                Object data) throws IOException {

        String json = gson.toJson(data);

        sendResponse(exchange, statusCode, json, "application/json");
    }
}
