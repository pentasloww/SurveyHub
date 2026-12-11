package com.surveyhub.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.surveyhub.dto.PublicSurveyResponse;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.service.PublicSurveyService;
import com.surveyhub.util.HttpUtils;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

public class PublicSurveyController implements HttpHandler {

    private final PublicSurveyService publicSurveyService;

    public PublicSurveyController(
            PublicSurveyService publicSurveyService
    ) {
        this.publicSurveyService = publicSurveyService;
    }

    @Override
    public void handle(HttpExchange exchange)
            throws IOException {

        exchange.getResponseHeaders()
                .set("Cache-Control", "no-store");

        try {

            if (!"GET".equals(exchange.getRequestMethod())) {

                exchange.getResponseHeaders()
                        .set("Allow", "GET");

                HttpUtils.sendJson(
                        exchange,
                        405,
                        Map.of("error", "Method not allowed")
                );

                return;
            }

            String path = exchange.getRequestURI().getPath();

            String prefix = "/api/public/surveys/";

            if (!path.startsWith(prefix)) {

                HttpUtils.sendJson(
                        exchange,
                        404,
                        Map.of("error", "Survey not found")
                );

                return;
            }

            String shareToken = path.substring(prefix.length());

            if (!shareToken.matches("[a-fA-F0-9]{32}")) {

                HttpUtils.sendJson(
                        exchange,
                        404,
                        Map.of("error", "Survey not found")
                );

                return;
            }

            PublicSurveyResponse survey =
                    publicSurveyService.getPublishedSurvey(
                            shareToken
                    );

            HttpUtils.sendJson(exchange, 200, survey);

        } catch (SurveyNotFoundException e) {

            HttpUtils.sendJson(
                    exchange,
                    404,
                    Map.of("error", e.getMessage())
            );

        } catch (SQLException e) {

            System.err.println(
                    "Public survey database error: "
                            + e.getSQLState()
            );

            HttpUtils.sendJson(
                    exchange,
                    500,
                    Map.of("error", "Internal server error")
            );

        } finally {
            exchange.close();
        }
    }
}