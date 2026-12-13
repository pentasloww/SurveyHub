package com.surveyhub.repository;

import java.sql.*;
import java.util.Optional;

public class QuestionYoutubeRepository {
    public void save(Connection connection, Long questionId, String videoId) throws SQLException {
        String sql = """
                INSERT INTO question_youtube (question_id, video_id) VALUES (?, ?)
                ON CONFLICT (question_id) DO UPDATE SET video_id = EXCLUDED.video_id
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, questionId);
            statement.setString(2, videoId);
            statement.executeUpdate();
        }
    }

    public void delete(Connection connection, Long questionId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM question_youtube WHERE question_id = ?")) {
            statement.setLong(1, questionId);
            statement.executeUpdate();
        }
    }

    public Optional<String> findForOwner(Connection connection, Long userId, Long surveyId,
                                         Long questionId) throws SQLException {
        String sql = """
                SELECT y.video_id FROM question_youtube y
                JOIN questions q ON q.id = y.question_id JOIN surveys s ON s.id = q.survey_id
                WHERE s.user_id = ? AND s.id = ? AND q.id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, surveyId);
            statement.setLong(3, questionId);
            return readId(statement);
        }
    }

    public Optional<String> findForPublic(Connection connection, String token, Long questionId)
            throws SQLException {
        String sql = """
                SELECT y.video_id FROM question_youtube y
                JOIN questions q ON q.id = y.question_id JOIN surveys s ON s.id = q.survey_id
                WHERE s.share_token = ? AND s.published = TRUE AND q.id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, token);
            statement.setLong(2, questionId);
            return readId(statement);
        }
    }

    private Optional<String> readId(PreparedStatement statement) throws SQLException {
        try (ResultSet result = statement.executeQuery()) {
            return result.next() ? Optional.of(result.getString("video_id")) : Optional.empty();
        }
    }
}
