package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Response;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ResponseRepository {

    public Response save(Response response)
            throws SQLException {

        String sql = """
                INSERT INTO responses (survey_id)
                VALUES (?)
                RETURNING id, submitted_at
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, response.getSurveyId());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    response.setId(resultSet.getLong("id"));

                    response.setSubmittedAt(
                            resultSet.getTimestamp("submitted_at")
                                    .toLocalDateTime()
                    );
                }
            }
        }

        return response;
    }
}