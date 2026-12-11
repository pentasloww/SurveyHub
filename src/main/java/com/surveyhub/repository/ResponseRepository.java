package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Response;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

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

    public Optional<Response> findById(Long id)
            throws SQLException {

        String sql = """
                SELECT id, survey_id, submitted_at
                FROM responses
                WHERE id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapResponse(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    private Response mapResponse(ResultSet resultSet)
            throws SQLException {

        Response response = new Response();

        response.setId(resultSet.getLong("id"));
        response.setSurveyId(resultSet.getLong("survey_id"));

        response.setSubmittedAt(
                resultSet.getTimestamp("submitted_at")
                        .toLocalDateTime()
        );

        return response;
    }
}