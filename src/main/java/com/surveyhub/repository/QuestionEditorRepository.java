package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.dto.QuestionRequest;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionType;

import java.util.HashSet;
import java.util.Set;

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
                boolean testMode = isTestMode(connection, surveyId);
                Set<Integer> correctIndexes = validateTestSettings(request, testMode);

                int position = nextPosition(connection, surveyId);

                String sql = """
                        INSERT INTO questions
                        (survey_id, question_text, question_type,
                         required, position, points, explanation)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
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
                    statement.setInt(6, testMode ? request.getPoints() : 1);
                    statement.setString(7, testMode ? request.getExplanation() : null);

                    try (ResultSet result = statement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Failed to create question");
                        }

                        questionId = result.getLong("id");
                    }
                }

                saveOptions(connection, questionId,
                        request.getOptions(), correctIndexes);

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
                boolean testMode = isTestMode(connection, surveyId);
                Set<Integer> correctIndexes = validateTestSettings(request, testMode);

                String sql = """
                        UPDATE questions
                        SET question_text = ?,
                            question_type = ?,
                            required = ?,
                            points = ?,
                            explanation = ?
                        WHERE id = ? AND survey_id = ?
                        """;

                try (PreparedStatement statement =
                             connection.prepareStatement(sql)) {

                    statement.setString(1,
                            request.getQuestionText().trim());
                    statement.setString(2,
                            request.getQuestionType().name());
                    statement.setBoolean(3, request.isRequired());
                    statement.setInt(4, testMode ? request.getPoints() : 1);
                    statement.setString(5, testMode ? request.getExplanation() : null);
                    statement.setLong(6, questionId);
                    statement.setLong(7, surveyId);

                    if (statement.executeUpdate() == 0) {
                        throw new SurveyNotFoundException(
                                "Question not found");
                    }
                }

                deleteOptions(connection, questionId);

                saveOptions(connection, questionId,
                        request.getOptions(), correctIndexes);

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

    public void checkEditable(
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

    private boolean isTestMode(Connection connection, Long surveyId)
            throws SQLException {

        String sql = "SELECT survey_mode FROM surveys WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, surveyId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new SurveyNotFoundException("Survey not found");
                }
                return "TEST".equals(result.getString("survey_mode"));
            }
        }
    }

    private Set<Integer> validateTestSettings(QuestionRequest request,
                                              boolean testMode) {
        if (!testMode) {
            return Set.of();
        }

        QuestionType type = request.getQuestionType();
        if (type != QuestionType.SINGLE_CHOICE
                && type != QuestionType.MULTIPLE_CHOICE) {
            throw new ValidationException("Tests support only choice questions");
        }

        if (request.getPoints() < 1 || request.getPoints() > 100) {
            throw new ValidationException("Points must be between 1 and 100");
        }
        if (request.getExplanation() != null
                && request.getExplanation().length() > 2000) {
            throw new ValidationException("Explanation is too long");
        }

        List<String> options = request.getOptions();
        List<Integer> indexes = request.getCorrectOptionIndexes();
        if (options == null || indexes.isEmpty()) {
            throw new ValidationException("Select at least one correct answer");
        }
        if (type == QuestionType.SINGLE_CHOICE && indexes.size() != 1) {
            throw new ValidationException("Select exactly one correct answer");
        }

        Set<Integer> correctIndexes = new HashSet<>();
        for (Integer index : indexes) {
            if (index == null || index < 0 || index >= options.size()
                    || !correctIndexes.add(index)) {
                throw new ValidationException("Invalid correct answer index");
            }
        }
        return correctIndexes;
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
            List<String> options,
            Set<Integer> correctIndexes) throws SQLException {

        if (options == null || options.isEmpty()) {
            return;
        }

        String sql = """
                INSERT INTO question_options
                (question_id, option_text, position, is_correct)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < options.size(); i++) {

                statement.setLong(1, questionId);
                statement.setString(2, options.get(i).trim());
                statement.setInt(3, i);
                statement.setBoolean(4, correctIndexes.contains(i));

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
