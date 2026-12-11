package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Answer;
import com.surveyhub.model.Response;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;

public class SubmissionRepository {

    public Response saveSubmission(
            Long surveyId,
            List<Answer> answers
    ) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                Response response =
                        saveResponse(connection, surveyId);

                saveAnswers(
                        connection,
                        response.getId(),
                        answers
                );

                connection.commit();

                return response;

            } catch (SQLException | RuntimeException e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }

                throw e;
            }
        }
    }

    private Response saveResponse(
            Connection connection,
            Long surveyId
    ) throws SQLException {

        String sql = """
                INSERT INTO responses (survey_id)
                VALUES (?)
                RETURNING id, submitted_at
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    Response response = new Response();

                    response.setId(
                            resultSet.getLong("id")
                    );

                    response.setSurveyId(surveyId);

                    response.setSubmittedAt(
                            resultSet.getTimestamp("submitted_at")
                                    .toLocalDateTime()
                    );

                    return response;
                }

                throw new SQLException(
                        "Failed to save survey response"
                );
            }
        }
    }

    private void saveAnswers(
            Connection connection,
            Long responseId,
            List<Answer> answers
    ) throws SQLException {

        String sql = """
                INSERT INTO answers
                (response_id, question_id, option_id, answer_text)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (Answer answer : answers) {

                statement.setLong(1, responseId);
                statement.setLong(2, answer.getQuestionId());

                if (answer.getOptionId() != null) {
                    statement.setLong(
                            3, answer.getOptionId()
                    );
                } else {
                    statement.setNull(3, Types.BIGINT);
                }

                statement.setString(
                        4, answer.getAnswerText()
                );

                statement.addBatch();
            }

            statement.executeBatch();
        }
    }
}