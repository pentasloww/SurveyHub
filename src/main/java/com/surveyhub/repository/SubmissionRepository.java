package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.dto.QuestionResponse;
import com.surveyhub.dto.TestResult;
import com.surveyhub.dto.TestHistoryItem;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.util.TestGrader;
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
                        shareToken, false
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

    public TestResult saveTestSubmission(String shareToken, Long userId,
                                         SubmissionRequest request) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Long surveyId = lockPublishedSurvey(connection, shareToken, true);
                if (findTestResponse(connection, surveyId, userId) != null) {
                    throw new ValidationException("Test already completed");
                }
                List<QuestionResponse> questions = loadQuestions(connection, surveyId);
                List<Answer> answers = SubmissionValidator.validate(request, questions);
                TestResult score = TestGrader.grade(questions, answers);
                String sql = """
                        INSERT INTO responses
                            (survey_id, participant_user_id, earned_points, max_points)
                        VALUES (?, ?, ?, ?)
                        RETURNING id, submitted_at
                        """;
                Long responseId;
                String submittedAt;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setLong(1, surveyId);
                    statement.setLong(2, userId);
                    statement.setInt(3, score.earnedPoints());
                    statement.setInt(4, score.maxPoints());
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new SQLException("Failed to save test response");
                        responseId = result.getLong("id");
                        submittedAt = result.getTimestamp("submitted_at").toLocalDateTime().toString();
                    }
                }
                saveAnswers(connection, responseId, answers);
                connection.commit();
                return score.withSubmission(responseId, submittedAt);
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public TestResult getTestResult(String shareToken, Long userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Long surveyId;
                String sql = """
                        SELECT id FROM surveys
                        WHERE share_token = ? AND survey_mode = 'TEST'
                        FOR UPDATE
                        """;
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, shareToken);
                    try (ResultSet result = statement.executeQuery()) {
                        if (!result.next()) throw new SurveyNotFoundException("Survey not found");
                        surveyId = result.getLong("id");
                    }
                }
                TestHistoryItem saved = findTestResponse(connection, surveyId, userId);
                if (saved == null) throw new SurveyNotFoundException("Test result not found");
                List<Answer> answers = new ArrayList<>();
                try (PreparedStatement statement = connection.prepareStatement("""
                        SELECT question_id, option_id, answer_text
                        FROM answers WHERE response_id = ?
                        """)) {
                    statement.setLong(1, saved.responseId());
                    try (ResultSet result = statement.executeQuery()) {
                        while (result.next()) {
                            Answer answer = new Answer();
                            answer.setQuestionId(result.getLong("question_id"));
                            answer.setOptionId(result.getObject("option_id", Long.class));
                            answer.setAnswerText(result.getString("answer_text"));
                            answers.add(answer);
                        }
                    }
                }
                TestResult score = TestGrader.grade(loadQuestions(connection, surveyId), answers);
                connection.commit();
                return new TestResult(saved.responseId(), saved.submittedAt(),
                        saved.earnedPoints(), saved.maxPoints(), score.questions());
            } catch (SQLException | RuntimeException e) {
                rollback(connection, e);
                throw e;
            }
        }
    }

    public List<TestHistoryItem> getTestHistory(Long userId) throws SQLException {
        String sql = """
                SELECT r.id, r.submitted_at, r.earned_points, r.max_points,
                       s.title, s.share_token
                FROM responses r JOIN surveys s ON s.id = r.survey_id
                WHERE r.participant_user_id = ? AND s.survey_mode = 'TEST'
                  AND r.earned_points IS NOT NULL AND r.max_points IS NOT NULL
                ORDER BY r.submitted_at DESC, r.id DESC
                """;
        List<TestHistoryItem> history = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) history.add(mapHistory(result));
            }
        }
        return history;
    }

    private TestHistoryItem findTestResponse(Connection connection, Long surveyId,
                                             Long userId) throws SQLException {
        String sql = """
                SELECT r.id, r.submitted_at, r.earned_points, r.max_points,
                       s.title, s.share_token
                FROM responses r JOIN surveys s ON s.id = r.survey_id
                WHERE r.survey_id = ? AND r.participant_user_id = ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, surveyId);
            statement.setLong(2, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapHistory(result) : null;
            }
        }
    }

    private TestHistoryItem mapHistory(ResultSet result) throws SQLException {
        return new TestHistoryItem(result.getLong("id"), result.getString("title"),
                result.getString("share_token"), result.getInt("earned_points"),
                result.getInt("max_points"),
                result.getTimestamp("submitted_at").toLocalDateTime().toString());
    }

    private Long lockPublishedSurvey(
            Connection connection,
            String shareToken, boolean testMode
    ) throws SQLException {

        String sql = """
                SELECT id, published, survey_mode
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

                if (testMode != "TEST".equals(resultSet.getString("survey_mode"))) {
                    throw new ValidationException(testMode
                            ? "This survey is not a test"
                            : "Use authenticated test submission");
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
                       required, position, points, explanation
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
                                    ),
                                    resultSet.getInt("points"),
                                    resultSet.getString("explanation")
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
                SELECT id, option_text, position, is_correct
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
                                    resultSet.getInt("position"),
                                    resultSet.getBoolean("is_correct")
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