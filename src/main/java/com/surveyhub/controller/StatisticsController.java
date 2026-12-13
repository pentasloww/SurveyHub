package com.surveyhub.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.surveyhub.dto.SurveyStatistics;
import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.SessionService;
import com.surveyhub.service.StatisticsService;
import com.surveyhub.service.CsvExportService;
import com.surveyhub.util.HttpUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class StatisticsController implements HttpHandler {

    private static final String BASE_PATH =
            "/api/statistics/";

    private static final String SESSION_COOKIE =
            "surveyhub_session";

    private final StatisticsService statisticsService;
    private final SessionService sessionService;
    private final AuthService authService;
    private final CsvExportService csvExportService;

    public StatisticsController(
            StatisticsService statisticsService,
            SessionService sessionService,
            AuthService authService
    ) {

        this.statisticsService = statisticsService;
        this.sessionService = sessionService;
        this.authService = authService;

        this.csvExportService =
                new CsvExportService(statisticsService);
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

                sendError(
                        exchange,
                        405,
                        "Method not allowed"
                );

                return;
            }

            Long userId = requireAuthentication(exchange);

            String path =
                    exchange.getRequestURI().getPath();

            if (!path.startsWith(BASE_PATH)) {

                sendError(exchange, 404, "Not found");

                return;
            }

            String relativePath =
                    path.substring(BASE_PATH.length());

            String[] parts =
                    relativePath.split("/", -1);

            if (parts.length == 1 && "overview".equals(parts[0])) {

                HttpUtils.sendJson(exchange, 200,
                        statisticsService.getOverview(userId));

            } else if (parts.length == 1) {

                Long surveyId = parseSurveyId(parts[0]);

                SurveyStatistics statistics =
                        statisticsService.getStatistics(
                                userId,
                                surveyId
                        );

                HttpUtils.sendJson(
                        exchange,
                        200,
                        statistics
                );

            } else if (parts.length == 2
                    && "export".equals(parts[1])) {

                Long surveyId = parseSurveyId(parts[0]);

                exportCsv(
                        exchange,
                        userId,
                        surveyId
                );

            } else {

                sendError(exchange, 404, "Not found");
            }

        } catch (AuthenticationException e) {

            sendError(exchange, 401, e.getMessage());

        } catch (SurveyNotFoundException e) {

            sendError(exchange, 404, e.getMessage());

        } catch (ValidationException e) {

            sendError(exchange, 400, e.getMessage());

        } catch (SQLException e) {

            System.err.println(
                    "Statistics database error: "
                            + e.getSQLState()
            );

            sendError(
                    exchange,
                    500,
                    "Internal server error"
            );

        } finally {

            exchange.close();
        }
    }

    private void exportCsv(
            HttpExchange exchange,
            Long userId,
            Long surveyId
    ) throws IOException, SQLException {

        String csv = csvExportService.exportSurvey(
                userId,
                surveyId
        );

        byte[] bytes = csv.getBytes(
                StandardCharsets.UTF_8
        );

        String fileName =
                "survey-" + surveyId + "-results.csv";

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/csv; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
                "Content-Disposition",
                "attachment; filename=\"" + fileName + "\""
        );

        exchange.getResponseHeaders().set(
                "X-Content-Type-Options",
                "nosniff"
        );

        exchange.sendResponseHeaders(
                200,
                bytes.length
        );

        try (var output = exchange.getResponseBody()) {

            output.write(bytes);
        }
    }

    private Long requireAuthentication(
            HttpExchange exchange
    ) throws SQLException {

        String token = getSessionToken(exchange);

        if (token == null || token.isBlank()) {

            throw new AuthenticationException(
                    "Authentication required"
            );
        }

        Long userId = sessionService.getUserId(token)
                .orElseThrow(
                        () -> new AuthenticationException(
                                "Authentication required"
                        )
                );

        authService.getCurrentUser(userId);

        return userId;
    }

    private String getSessionToken(
            HttpExchange exchange
    ) {

        String cookieHeader = exchange
                .getRequestHeaders()
                .getFirst("Cookie");

        if (cookieHeader == null) {
            return null;
        }

        for (String cookie : cookieHeader.split(";")) {

            String[] parts =
                    cookie.trim().split("=", 2);

            if (parts.length == 2
                    && SESSION_COOKIE.equals(parts[0])) {

                return parts[1];
            }
        }

        return null;
    }

    private Long parseSurveyId(String value) {

        try {

            long surveyId = Long.parseLong(value);

            if (surveyId <= 0) {

                throw new ValidationException(
                        "Invalid survey ID"
                );
            }

            return surveyId;

        } catch (NumberFormatException e) {

            throw new ValidationException(
                    "Invalid survey ID"
            );
        }
    }

    private void sendError(
            HttpExchange exchange,
            int status,
            String message
    ) throws IOException {

        HttpUtils.sendJson(
                exchange,
                status,
                Map.of("error", message)
        );
    }
}