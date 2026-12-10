package com.surveyhub.config;

public class DatabaseConfig {

    public static final String URL =
            "jdbc:postgresql://localhost:5432/surveyhub";

    public static final String USER = "postgres";

    public static final String PASSWORD =
            System.getenv("DB_PASSWORD");

    private DatabaseConfig() {
    }
}