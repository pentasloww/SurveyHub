package com.surveyhub.repository;

import com.surveyhub.model.QuestionAudio;
import java.sql.*;
import java.util.Optional;

public class QuestionAudioRepository {
    public void save(Connection connection, QuestionAudio audio) throws SQLException {
        String sql = """
                INSERT INTO question_audio (question_id, file_name, content_type, audio_data)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (question_id) DO UPDATE SET
                    file_name = EXCLUDED.file_name,
                    content_type = EXCLUDED.content_type,
                    audio_data = EXCLUDED.audio_data,
                    created_at = CURRENT_TIMESTAMP
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, audio.questionId());
            statement.setString(2, audio.fileName());
            statement.setString(3, audio.contentType());
            statement.setBytes(4, audio.audioData());
            statement.executeUpdate();
        }
    }

    public boolean delete(Connection connection, Long questionId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "DELETE FROM question_audio WHERE question_id = ?")) {
            statement.setLong(1, questionId);
            return statement.executeUpdate() > 0;
        }
    }

    public boolean existsInSurvey(Connection connection, Long surveyId, Long questionId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT EXISTS (SELECT 1 FROM questions WHERE id = ? AND survey_id = ?)")) {
            statement.setLong(1, questionId);
            statement.setLong(2, surveyId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getBoolean(1);
            }
        }
    }

    public Optional<QuestionAudio> findForOwner(Connection connection, Long userId,
                                                Long surveyId, Long questionId) throws SQLException {
        String sql = """
                SELECT a.question_id, a.file_name, a.content_type, a.audio_data
                FROM question_audio a JOIN questions q ON q.id = a.question_id
                JOIN surveys s ON s.id = q.survey_id
                WHERE s.user_id = ? AND s.id = ? AND q.id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            statement.setLong(2, surveyId);
            statement.setLong(3, questionId);
            return readAudio(statement);
        }
    }

    public Optional<QuestionAudio> findForPublic(Connection connection, String token,
                                                 Long questionId) throws SQLException {
        String sql = """
                SELECT a.question_id, a.file_name, a.content_type, a.audio_data
                FROM question_audio a JOIN questions q ON q.id = a.question_id
                JOIN surveys s ON s.id = q.survey_id
                WHERE s.share_token = ? AND s.published = TRUE AND q.id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, token);
            statement.setLong(2, questionId);
            return readAudio(statement);
        }
    }

    private Optional<QuestionAudio> readAudio(PreparedStatement statement) throws SQLException {
        try (ResultSet result = statement.executeQuery()) {
            if (!result.next()) return Optional.empty();
            return Optional.of(new QuestionAudio(result.getLong("question_id"),
                    result.getString("file_name"), result.getString("content_type"),
                    result.getBytes("audio_data")));
        }
    }
}
