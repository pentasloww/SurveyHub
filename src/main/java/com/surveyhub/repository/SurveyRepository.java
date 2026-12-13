package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Survey;
import com.surveyhub.model.SurveyMode;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SurveyRepository {

    public Survey save(Survey survey) throws SQLException {
        String sql = """
                INSERT INTO surveys
                (user_id, title, description, share_token, published, survey_mode)
                VALUES (?, ?, ?, ?, ?, ?)
                RETURNING id, created_at
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, survey.getUserId());
            statement.setString(2, survey.getTitle());
            statement.setString(3, survey.getDescription());
            statement.setString(4, survey.getShareToken());
            statement.setBoolean(5, survey.isPublished());
            statement.setString(6, survey.getSurveyMode().name());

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

    public List<Survey> findByUserId(Long userId) throws SQLException {
        String sql = """
                SELECT id, user_id, title, description,
                       share_token, published, created_at, survey_mode
                FROM surveys
                WHERE user_id = ?
                ORDER BY created_at DESC, id DESC
                """;

        List<Survey> surveys = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    surveys.add(mapSurvey(resultSet));
                }
            }
        }

        return surveys;
    }

    public Optional<Survey> findById(Long id) throws SQLException {
        String sql = """
                SELECT id, user_id, title, description,
                       share_token, published, created_at, survey_mode
                FROM surveys
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapSurvey(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Survey> findByShareToken(String shareToken)
            throws SQLException {

        String sql = """
                SELECT id, user_id, title, description,
                       share_token, published, created_at, survey_mode
                FROM surveys
                WHERE share_token = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, shareToken);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapSurvey(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public boolean update(Survey survey) throws SQLException {
        String sql = """
                UPDATE surveys
                SET title = ?, description = ?
                WHERE id = ? AND user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, survey.getTitle());
            statement.setString(2, survey.getDescription());
            statement.setLong(3, survey.getId());
            statement.setLong(4, survey.getUserId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updatePublishedStatus(
            Long surveyId, Long userId, boolean published
    ) throws SQLException {

        String sql = """
                UPDATE surveys
                SET published = ?
                WHERE id = ? AND user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBoolean(1, published);
            statement.setLong(2, surveyId);
            statement.setLong(3, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(Long surveyId, Long userId)
            throws SQLException {

        String sql = """
                DELETE FROM surveys
                WHERE id = ? AND user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);
            statement.setLong(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    private Survey mapSurvey(ResultSet resultSet) throws SQLException {
        Survey survey = new Survey();

        survey.setId(resultSet.getLong("id"));
        survey.setUserId(resultSet.getLong("user_id"));
        survey.setTitle(resultSet.getString("title"));
        survey.setDescription(resultSet.getString("description"));
        survey.setShareToken(resultSet.getString("share_token"));
        survey.setPublished(resultSet.getBoolean("published"));
        survey.setSurveyMode(SurveyMode.valueOf(resultSet.getString("survey_mode")));
        survey.setCreatedAt(
                resultSet.getTimestamp("created_at")
                        .toLocalDateTime()
        );

        return survey;
    }
}
