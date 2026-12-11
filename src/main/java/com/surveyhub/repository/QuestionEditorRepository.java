package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.dto.QuestionRequest;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;

import java.sql.*;
import java.util.List;

public class QuestionEditorRepository {

    public Long create(
            Long userId,
            Long surveyId,
            QuestionRequest request) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                checkEditable(connection, userId, surveyId);

                int position = nextPosition(connection, surveyId);

                String sql = """
                        INSERT INTO questions
                        (survey_id, question_text, question_type,
                         required, position)
                        VALUES (?, ?, ?, ?, ?)
                        RETURNING id
                        """;

                Long questionId;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setLong(1, surveyId);
                    statement.setString(2,
                            request.getQuestionText().trim());
                    statement.setString(3,
                            request.getQuestionType().name());
                    statement.setBoolean(4, request.isRequired());
                    statement.setInt(5, position);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Failed to create question");
                        }

                        questionId = result.getLong("id");
                    }
                }

                saveOptions(connection, questionId,
                        request.getOptions());

                connection.commit();

                return questionId;

            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public void update(
            Long userId,
            Long surveyId,
            Long questionId,
            QuestionRequest request) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                checkEditable(connection, userId, surveyId);

                String sql = """
                        UPDATE questions
                        SET question_text = ?,
                            question_type = ?,
                            required = ?
                        WHERE id = ? AND survey_id = ?
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setString(1,
                            request.getQuestionText().trim());
                    statement.setString(2,
                            request.getQuestionType().name());
                    statement.setBoolean(3, request.isRequired());
                    statement.setLong(4, questionId);
                    statement.setLong(5, surveyId);

                    if (statement.executeUpdate() == 0) {
                        throw new SurveyNotFoundException(
                                "Question not found");
                    }
                }

                deleteOptions(connection, questionId);

                saveOptions(connection, questionId,
                        request.getOptions());

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public void delete(
            Long userId,
            Long surveyId,
            Long questionId) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                checkEditable(connection, userId, surveyId);

                String sql = """
                        DELETE FROM questions
                        WHERE id = ? AND survey_id = ?
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setLong(1, questionId);
                    statement.setLong(2, surveyId);

                    if (statement.executeUpdate() == 0) {
                        throw new SurveyNotFoundException(
                                "Question not found");
                    }
                }

                connection.commit();

            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    private void checkEditable(
            Connection connection,
            Long userId,
            Long surveyId) throws SQLException {

        String sql = """
                SELECT published
                FROM surveys
                WHERE id = ? AND user_id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);
            statement.setLong(2, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (!result.next()) {
                    throw new SurveyNotFoundException(
                            "Survey not found");
                }

                if (result.getBoolean("published")) {
                    throw new ValidationException(
                            "Published survey cannot be edited");
                }
            }
        }

        String responseSql = """
                SELECT EXISTS (
                    SELECT 1
                    FROM responses
                    WHERE survey_id = ?
                )
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(responseSql)) {

            statement.setLong(1, surveyId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next() && result.getBoolean(1)) {
                    throw new ValidationException(
                            "Survey with responses cannot be edited");
                }
            }
        }
    }

    private int nextPosition(
            Connection connection,
            Long surveyId) throws SQLException {

        String sql = """
                SELECT COALESCE(MAX(position), -1) + 1
                FROM questions
                WHERE survey_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);

            try (ResultSet result = statement.executeQuery()) {

                result.next();

                return result.getInt(1);
            }
        }
    }

    private void saveOptions(
            Connection connection,
            Long questionId,
            List<String> options) throws SQLException {

        if (options == null || options.isEmpty()) {
            return;
        }

        String sql = """
                INSERT INTO question_options
                (question_id, option_text, position)
                VALUES (?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < options.size(); i++) {

                statement.setLong(1, questionId);
                statement.setString(2, options.get(i).trim());
                statement.setInt(3, i);

                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    private void deleteOptions(
            Connection connection,
            Long questionId) throws SQLException {

        String sql = """
                DELETE FROM question_options
                WHERE question_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);
            statement.executeUpdate();
        }
    }

    private void rollback(
            Connection connection,
            Throwable error) {

        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            error.addSuppressed(rollbackError);
        }
    }
}