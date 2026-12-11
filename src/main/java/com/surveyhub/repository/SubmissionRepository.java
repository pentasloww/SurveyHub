package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.dto.QuestionResponse;
import com.surveyhub.dto.SubmissionRequest;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.model.Answer;
import com.surveyhub.model.Response;
import com.surveyhub.model.QuestionType;
import com.surveyhub.util.SubmissionValidator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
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

                rollback(connection, e);

                throw e;
            }
        }
    }

    public Response savePublishedSubmission(
            String shareToken,
            SubmissionRequest request
    ) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                Long surveyId = lockPublishedSurvey(
                        connection,
                        shareToken
                );

                List<QuestionResponse> questions =
                        loadQuestions(connection, surveyId);

                List<Answer> answers =
                        SubmissionValidator.validate(
                                request,
                                questions
                        );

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

                rollback(connection, e);

                throw e;
            }
        }
    }

    private Long lockPublishedSurvey(
            Connection connection,
            String shareToken
    ) throws SQLException {

        String sql = """
                SELECT id, published
                FROM surveys
                WHERE share_token = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, shareToken);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (!resultSet.next()
                        || !resultSet.getBoolean("published")) {

                    throw new SurveyNotFoundException(
                            "Survey not found"
                    );
                }

                return resultSet.getLong("id");
            }
        }
    }

    private List<QuestionResponse> loadQuestions(
            Connection connection,
            Long surveyId
    ) throws SQLException {

        String sql = """
                SELECT id, question_text, question_type,
                       required, position
                FROM questions
                WHERE survey_id = ?
                ORDER BY position
                """;

        List<QuestionResponse> questions =
                new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    Long questionId =
                            resultSet.getLong("id");

                    questions.add(
                            new QuestionResponse(
                                    questionId,
                                    resultSet.getString(
                                            "question_text"
                                    ),
                                    QuestionType.valueOf(
                                            resultSet.getString(
                                                    "question_type"
                                            )
                                    ),
                                    resultSet.getBoolean(
                                            "required"
                                    ),
                                    resultSet.getInt(
                                            "position"
                                    ),
                                    loadOptions(
                                            connection,
                                            questionId
                                    )
                            )
                    );
                }
            }
        }

        return questions;
    }

    private List<QuestionResponse.OptionResponse> loadOptions(
            Connection connection,
            Long questionId
    ) throws SQLException {

        String sql = """
                SELECT id, option_text, position
                FROM question_options
                WHERE question_id = ?
                ORDER BY position
                """;

        List<QuestionResponse.OptionResponse> options =
                new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    options.add(
                            new QuestionResponse.OptionResponse(
                                    resultSet.getLong("id"),
                                    resultSet.getString(
                                            "option_text"
                                    ),
                                    resultSet.getInt("position")
                            )
                    );
                }
            }
        }

        return options;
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

    private void rollback(
            Connection connection,
            Exception exception
    ) {

        try {

            connection.rollback();

        } catch (SQLException rollbackException) {

            exception.addSuppressed(rollbackException);
        }
    }
}