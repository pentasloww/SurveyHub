package com.surveyhub.controller;

import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionPdf;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.QuestionPdfService;
import com.surveyhub.service.SessionService;
import com.surveyhub.util.HttpUtils;
import com.surveyhub.util.PdfValidator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class QuestionPdfController implements HttpHandler {

    private final QuestionPdfService pdfService;
    private final SessionService sessionService;
    private final AuthService authService;

    public QuestionPdfController(QuestionPdfService pdfService,
                                 SessionService sessionService, AuthService authService) {
        this.pdfService = pdfService;
        this.sessionService = sessionService;
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
            String[] parts = exchange.getRequestURI().getPath().split("/", -1);

            if (parts.length == 5 && "api".equals(parts[1])
                    && "question-pdf".equals(parts[2])) {
                handleOwner(exchange, parts);
            } else if (parts.length == 6 && "api".equals(parts[1])
                    && "public".equals(parts[2]) && "question-pdf".equals(parts[3])) {
                handlePublic(exchange, parts);
            } else {
                sendError(exchange, 404, "Endpoint not found");
            }
        } catch (AuthenticationException e) {
            sendError(exchange, 401, e.getMessage());
        } catch (SurveyNotFoundException e) {
            sendError(exchange, 404, e.getMessage());
        } catch (ValidationException e) {
            sendError(exchange, 400, e.getMessage());
        } catch (SQLException e) {
            System.err.println("Question PDF database error: " + e.getSQLState());
            sendError(exchange, 500, "Internal server error");
        } finally {
            exchange.close();
        }
    }

    private void handleOwner(HttpExchange exchange, String[] parts)
            throws IOException, SQLException {
        Long userId = authenticate(exchange);
        Long surveyId = parseId(parts[3]);
        Long questionId = parseId(parts[4]);

        switch (exchange.getRequestMethod()) {
            case "GET" -> sendPdf(exchange, pdfService.getOwnerPdf(userId, surveyId, questionId)
                    .orElseThrow(() -> new SurveyNotFoundException("PDF not found")));
            case "HEAD" -> {
                var info = pdfService.getOwnerInfo(userId, surveyId, questionId)
                        .orElseThrow(() -> new SurveyNotFoundException("PDF not found"));
                sendInfo(exchange, info.fileName(), info.size());
            }
            case "PUT" -> uploadPdf(exchange, userId, surveyId, questionId);
            case "DELETE" -> {
                pdfService.deletePdf(userId, surveyId, questionId);
                HttpUtils.sendJson(exchange, 200, Map.of("message", "PDF deleted"));
            }
            default -> methodNotAllowed(exchange, "GET, HEAD, PUT, DELETE");
        }
    }

    private void handlePublic(HttpExchange exchange, String[] parts)
            throws IOException, SQLException {
        String token = parts[4];
        Long questionId = parseId(parts[5]);

        switch (exchange.getRequestMethod()) {
            case "GET" -> sendPdf(exchange, pdfService.getPublicPdf(token, questionId)
                    .orElseThrow(() -> new SurveyNotFoundException("PDF not found")));
            case "HEAD" -> {
                var info = pdfService.getPublicInfo(token, questionId)
                        .orElseThrow(() -> new SurveyNotFoundException("PDF not found"));
                sendInfo(exchange, info.fileName(), info.size());
            }
            default -> methodNotAllowed(exchange, "GET, HEAD");
        }
    }

    private void uploadPdf(HttpExchange exchange, Long userId, Long surveyId, Long questionId)
            throws IOException, SQLException {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        if (!"application/pdf".equals(contentType)) {
            sendError(exchange, 415, "Unsupported PDF format");
            return;
        }
        String encodedName = exchange.getRequestHeaders().getFirst("X-File-Name");
        if (encodedName == null || encodedName.isBlank()) {
            throw new ValidationException("Invalid file name");
        }
        String fileName;
        try {
            fileName = URLDecoder.decode(encodedName, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid file name");
        }
        if (fileName.indexOf('/') >= 0 || fileName.indexOf('\\') >= 0) {
            throw new ValidationException("Invalid file name");
        }

        byte[] data = exchange.getRequestBody().readNBytes(PdfValidator.MAX_PDF_SIZE + 1);
        if (data.length > PdfValidator.MAX_PDF_SIZE) {
            sendError(exchange, 413, "PDF exceeds 10 MB");
            return;
        }
        pdfService.savePdf(userId, surveyId, questionId, fileName, contentType, data);
        HttpUtils.sendJson(exchange, 200, Map.of("message", "PDF saved"));
    }

    private void setPdfHeaders(HttpExchange exchange, String fileName) {
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                .replace("+", "%20").replace("*", "%2A");
        exchange.getResponseHeaders().set("Content-Type", "application/pdf");
        exchange.getResponseHeaders().set("Content-Disposition",
                "attachment; filename=\"document.pdf\"; filename*=UTF-8''" + encoded);
        exchange.getResponseHeaders().set("X-File-Name", encoded);
        exchange.getResponseHeaders().set("Content-Security-Policy", "default-src 'none'; sandbox");
    }

    private void sendInfo(HttpExchange exchange, String fileName, long size) throws IOException {
        setPdfHeaders(exchange, fileName);
        exchange.getResponseHeaders().set("Content-Length", Long.toString(size));
        exchange.sendResponseHeaders(200, -1);
    }

    private void sendPdf(HttpExchange exchange, QuestionPdf pdf) throws IOException {
        setPdfHeaders(exchange, pdf.fileName());
        byte[] data = pdf.pdfData();
        exchange.sendResponseHeaders(200, data.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(data);
        }
    }

    private Long authenticate(HttpExchange exchange) throws SQLException {
        Long userId = sessionService.getUserId(getSessionToken(exchange))
                .orElseThrow(() -> new AuthenticationException("Authentication required"));
        authService.getCurrentUser(userId);
        return userId;
    }

    private String getSessionToken(HttpExchange exchange) {
        List<String> headers = exchange.getRequestHeaders().get("Cookie");
        if (headers == null) return null;
        for (String header : headers) {
            for (String cookie : header.split(";")) {
                String[] parts = cookie.trim().split("=", 2);
                if (parts.length == 2 && "surveyhub_session".equals(parts[0])) {
                    return parts[1];
                }
            }
        }
        return null;
    }

    private Long parseId(String value) {
        try {
            long id = Long.parseLong(value);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid ID");
        }
    }

    private void methodNotAllowed(HttpExchange exchange, String allowed) throws IOException {
        exchange.getResponseHeaders().set("Allow", allowed);
        sendError(exchange, 405, "Method not allowed");
    }

    private void sendError(HttpExchange exchange, int status, String message) throws IOException {
        if ("HEAD".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(status, -1);
        } else {
            HttpUtils.sendJson(exchange, status, Map.of("error", message));
        }
    }
}
