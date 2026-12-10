package com.surveyhub;

import com.sun.net.httpserver.HttpServer;
import com.surveyhub.config.ServerConfig;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class Main {

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(
                new InetSocketAddress(ServerConfig.HOST, ServerConfig.PORT), 0);

        server.createContext("/", exchange -> {
            String response = "Welcome to SurveyHub!";
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                    "Content-Type", "text/plain; charset=UTF-8");

            exchange.sendResponseHeaders(200, bytes.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(bytes);
            }
        });

        server.start();

        System.out.println("SurveyHub server started");
        System.out.println("http://" + ServerConfig.HOST
                + ":" + ServerConfig.PORT);
    }
}
