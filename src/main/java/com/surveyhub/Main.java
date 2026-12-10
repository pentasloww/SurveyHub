package com.surveyhub;

import com.sun.net.httpserver.HttpServer;
import com.surveyhub.config.ServerConfig;
import com.surveyhub.controller.HealthController;
import com.surveyhub.controller.HomeController;
import com.surveyhub.controller.StaticFileController;

import java.io.IOException;
import java.net.InetSocketAddress;

public class Main {

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(
                        ServerConfig.HOST, ServerConfig.PORT), 0);

        server.createContext("/", new HomeController());
        server.createContext("/api/health", new HealthController());
        server.createContext("/static/", new StaticFileController());

        server.start();

        System.out.println("SurveyHub server started");
        System.out.println("http://" + ServerConfig.HOST
                + ":" + ServerConfig.PORT);
    }
}
