package com.surveyhub;

import com.sun.net.httpserver.HttpServer;
import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.config.ServerConfig;
import com.surveyhub.controller.AuthController;
import com.surveyhub.controller.HealthController;
import com.surveyhub.controller.HomeController;
import com.surveyhub.controller.StaticFileController;
import com.surveyhub.controller.SurveyController;
import com.surveyhub.controller.QuestionController;
import com.surveyhub.controller.PublicSurveyController;
import com.surveyhub.controller.StatisticsController;
import com.surveyhub.controller.QuestionImageController;
import com.surveyhub.controller.QuestionAudioController;
import com.surveyhub.controller.QuestionVideoController;
import com.surveyhub.controller.QuestionPdfController;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.SessionService;
import com.surveyhub.service.SurveyService;
import com.surveyhub.service.QuestionService;
import com.surveyhub.service.PublicSurveyService;
import com.surveyhub.service.StatisticsService;
import com.surveyhub.service.QuestionImageService;
import com.surveyhub.service.QuestionAudioService;
import com.surveyhub.service.QuestionVideoService;
import com.surveyhub.service.QuestionPdfService;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args)
            throws IOException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            System.out.println(
                    "Database connection successful!"
            );

        } catch (SQLException e) {

            System.err.println(
                    "Database connection failed: "
                            + e.getMessage()
            );

            return;
        }

        HttpServer server = HttpServer.create(
                new InetSocketAddress(
                        ServerConfig.HOST,
                        ServerConfig.PORT
                ),
                0
        );

        AuthService authService =
                new AuthService();

        SessionService sessionService =
                new SessionService();

        SurveyService surveyService =
                new SurveyService();

        QuestionService questionService =
                new QuestionService();

        PublicSurveyService publicSurveyService =
                new PublicSurveyService();

        StatisticsService statisticsService =
                new StatisticsService();

        QuestionImageService questionImageService =
                new QuestionImageService();

        QuestionImageController imageController =
                new QuestionImageController(
                        questionImageService,
                        sessionService,
                        authService
                );

        server.createContext(
                "/",
                new HomeController()
        );

        server.createContext(
                "/api/health",
                new HealthController()
        );

        server.createContext(
                "/static/",
                new StaticFileController()
        );

        server.createContext(
                "/api/auth/",
                new AuthController(
                        authService,
                        sessionService
                )
        );

        server.createContext(
                "/api/surveys",
                new SurveyController(
                        surveyService,
                        sessionService,
                        authService
                )
        );

        server.createContext(
                "/api/questions/",
                new QuestionController(
                        questionService,
                        sessionService,
                        authService
                )
        );

        server.createContext(
                "/api/public/surveys/",
                new PublicSurveyController(
                        publicSurveyService,
                        sessionService,
                        authService
                )
        );

        server.createContext(
                "/api/statistics/",
                new StatisticsController(
                        statisticsService,
                        sessionService,
                        authService
                )
        );

        server.createContext(
                "/api/question-images/",
                imageController
        );

        server.createContext(
                "/api/public/question-images/",
                imageController
        );

        QuestionAudioController audioController =
                new QuestionAudioController(
                        new QuestionAudioService(),
                        sessionService,
                        authService
                );

        server.createContext(
                "/api/question-audio/",
                audioController
        );

        server.createContext(
                "/api/public/question-audio/",
                audioController
        );

        QuestionVideoController videoController =
                new QuestionVideoController(
                        new QuestionVideoService(),
                        sessionService,
                        authService
                );

        server.createContext(
                "/api/question-video/",
                videoController
        );

        server.createContext(
                "/api/public/question-video/",
                videoController
        );

        server.createContext(
                "/api/question-youtube/",
                videoController
        );

        server.createContext(
                "/api/public/question-youtube/",
                videoController
        );

        QuestionPdfController pdfController =
                new QuestionPdfController(
                        new QuestionPdfService(),
                        sessionService,
                        authService
                );

        server.createContext(
                "/api/question-pdf/",
                pdfController
        );

        server.createContext(
                "/api/public/question-pdf/",
                pdfController
        );

        server.start();

        System.out.println(
                "SurveyHub server started"
        );

        System.out.println(
                "http://" + ServerConfig.HOST
                        + ":" + ServerConfig.PORT
        );
    }
}