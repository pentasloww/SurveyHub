package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Survey;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SurveyRepository {

    public Survey save(Survey survey) throws SQLException {
        String sql = """
                INSERT INTO surveys
                (user_id, title, description, share_token, published)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id, created_at
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, survey.getUserId());
            statement.setString(2, survey.getTitle());
            statement.setString(3, survey.getDescription());
            statement.setString(4, survey.getShareToken());
            statement.setBoolean(5, survey.isPublished());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    survey.setId(resultSet.getLong("id"));
                    survey.setCreatedAt(
                            resultSet.getTimestamp("created_at")
                                    .toLocalDateTime()
                    );
                }
            }
        }

        return survey;
    }
}