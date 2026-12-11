package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Response;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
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

    public List<Response> findBySurveyId(Long surveyId)
            throws SQLException {

        String sql = """
                SELECT id, survey_id, submitted_at
                FROM responses
                WHERE survey_id = ?
                ORDER BY submitted_at DESC, id DESC
                """;

        List<Response> responses = new ArrayList<>();

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    responses.add(mapResponse(resultSet));
                }
            }
        }

        return responses;
    }

    public long countBySurveyId(Long surveyId)
            throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM responses
                WHERE survey_id = ?
                """;

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getLong(1);
                }
            }
        }

        return 0;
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