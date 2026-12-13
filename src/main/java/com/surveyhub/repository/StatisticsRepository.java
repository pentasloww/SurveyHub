package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.dto.OptionStatistics;
import com.surveyhub.dto.QuestionStatistics;
import com.surveyhub.dto.SurveyStatistics;
import com.surveyhub.dto.StatisticsOverview;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.model.QuestionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StatisticsRepository {

    public StatisticsOverview getOverview(Long userId) throws SQLException {
        String sql = """
                WITH owned_surveys AS (
                    SELECT id, published FROM surveys WHERE user_id = ?
                ), response_counts AS (
                    SELECT r.survey_id, COUNT(*) AS total
                    FROM responses r JOIN owned_surveys s ON s.id = r.survey_id
                    GROUP BY r.survey_id
                ), question_counts AS (
                    SELECT q.survey_id, COUNT(*) AS total
                    FROM questions q JOIN owned_surveys s ON s.id = q.survey_id
                    GROUP BY q.survey_id
                ), answered_counts AS (
                    SELECT r.survey_id,
                           COUNT(DISTINCT (a.response_id, a.question_id)) AS total
                    FROM answers a
                    JOIN responses r ON r.id = a.response_id
                    JOIN owned_surveys s ON s.id = r.survey_id
                    JOIN questions q ON q.id = a.question_id AND q.survey_id = s.id
                    GROUP BY r.survey_id
                )
                SELECT COUNT(*) AS surveys,
                       COUNT(*) FILTER (WHERE s.published) AS published,
                       COALESCE(SUM(rc.total), 0) AS responses,
                       COALESCE(SUM(ac.total), 0) AS answered,
                       COALESCE(SUM(COALESCE(rc.total, 0) * COALESCE(qc.total, 0)), 0) AS possible
                FROM owned_surveys s
                LEFT JOIN response_counts rc ON rc.survey_id = s.id
                LEFT JOIN question_counts qc ON qc.survey_id = s.id
                LEFT JOIN answered_counts ac ON ac.survey_id = s.id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return new StatisticsOverview(result.getLong("surveys"),
                        result.getLong("published"), result.getLong("responses"),
                        result.getLong("answered"), result.getLong("possible"));
            }
        }
    }

    public SurveyStatistics getStatistics(
            Long surveyId,
            Long userId
    ) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            connection.setTransactionIsolation(
                    Connection.TRANSACTION_REPEATABLE_READ
            );

            connection.setReadOnly(true);
            connection.setAutoCommit(false);

            try {

                SurveyStatistics statistics =
                        loadStatistics(
                                connection,
                                surveyId,
                                userId
                        );

                connection.commit();

                return statistics;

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

    private SurveyStatistics loadStatistics(
            Connection connection,
            Long surveyId,
            Long userId
    ) throws SQLException {

        String sql = """
                SELECT title, description, published
                FROM surveys
                WHERE id = ? AND user_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);
            statement.setLong(2, userId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (!resultSet.next()) {

                    throw new SurveyNotFoundException(
                            "Survey not found"
                    );
                }

                String title =
                        resultSet.getString("title");

                String description =
                        resultSet.getString("description");

                boolean published =
                        resultSet.getBoolean("published");

                long totalResponses =
                        countResponses(connection, surveyId);

                List<QuestionStatistics> questions =
                        loadQuestions(
                                connection,
                                surveyId,
                                totalResponses
                        );

                return new SurveyStatistics(
                        surveyId,
                        title,
                        description,
                        published,
                        totalResponses,
                        questions.size(),
                        questions
                );
            }
        }
    }

    private long countResponses(
            Connection connection,
            Long surveyId
    ) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM responses
                WHERE survey_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                resultSet.next();

                return resultSet.getLong(1);
            }
        }
    }

    private List<QuestionStatistics> loadQuestions(
            Connection connection,
            Long surveyId,
            long totalResponses
    ) throws SQLException {

        String sql = """
                SELECT id, question_text,
                       question_type, required
                FROM questions
                WHERE survey_id = ?
                ORDER BY position
                """;

        List<QuestionStatistics> questions =
                new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    Long questionId =
                            resultSet.getLong("id");

                    String questionText =
                            resultSet.getString(
                                    "question_text"
                            );

                    QuestionType questionType =
                            QuestionType.valueOf(
                                    resultSet.getString(
                                            "question_type"
                                    )
                            );

                    boolean required =
                            resultSet.getBoolean("required");

                    long answeredCount =
                            countAnswered(
                                    connection,
                                    questionId,
                                    surveyId
                            );

                    long skippedCount =
                            totalResponses - answeredCount;

                    List<OptionStatistics> options =
                            List.of();

                    List<String> textAnswers =
                            List.of();

                    if (questionType == QuestionType.TEXT) {

                        textAnswers = loadTextAnswers(
                                connection,
                                questionId,
                                surveyId
                        );

                    } else {

                        options = loadOptionStatistics(
                                connection,
                                questionId,
                                surveyId,
                                answeredCount
                        );
                    }

                    questions.add(
                            new QuestionStatistics(
                                    questionId,
                                    questionText,
                                    questionType,
                                    required,
                                    answeredCount,
                                    skippedCount,
                                    options,
                                    textAnswers
                            )
                    );
                }
            }
        }

        return questions;
    }

    private long countAnswered(
            Connection connection,
            Long questionId,
            Long surveyId
    ) throws SQLException {

        String sql = """
                SELECT COUNT(DISTINCT a.response_id)
                FROM answers a
                JOIN responses r
                    ON r.id = a.response_id
                WHERE a.question_id = ?
                  AND r.survey_id = ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);
            statement.setLong(2, surveyId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                resultSet.next();

                return resultSet.getLong(1);
            }
        }
    }

    private List<OptionStatistics> loadOptionStatistics(
            Connection connection,
            Long questionId,
            Long surveyId,
            long answeredCount
    ) throws SQLException {

        String sql = """
                SELECT qo.id,
                       qo.option_text,
                       COUNT(DISTINCT r.id) AS answer_count
                FROM question_options qo
                LEFT JOIN answers a
                    ON a.option_id = qo.id
                    AND a.question_id = qo.question_id
                LEFT JOIN responses r
                    ON r.id = a.response_id
                    AND r.survey_id = ?
                WHERE qo.question_id = ?
                GROUP BY qo.id, qo.option_text, qo.position
                ORDER BY qo.position
                """;

        List<OptionStatistics> options =
                new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, surveyId);
            statement.setLong(2, questionId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    long answerCount =
                            resultSet.getLong("answer_count");

                    double percentage =
                            calculatePercentage(
                                    answerCount,
                                    answeredCount
                            );

                    options.add(
                            new OptionStatistics(
                                    resultSet.getLong("id"),
                                    resultSet.getString(
                                            "option_text"
                                    ),
                                    answerCount,
                                    percentage
                            )
                    );
                }
            }
        }

        return options;
    }

    private List<String> loadTextAnswers(
            Connection connection,
            Long questionId,
            Long surveyId
    ) throws SQLException {

        String sql = """
                SELECT a.answer_text
                FROM answers a
                JOIN responses r
                    ON r.id = a.response_id
                WHERE a.question_id = ?
                  AND r.survey_id = ?
                  AND a.answer_text IS NOT NULL
                ORDER BY r.submitted_at DESC, a.id DESC
                """;

        List<String> answers = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, questionId);
            statement.setLong(2, surveyId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                while (resultSet.next()) {

                    answers.add(
                            resultSet.getString("answer_text")
                    );
                }
            }
        }

        return answers;
    }

    private double calculatePercentage(
            long answerCount,
            long answeredCount
    ) {

        if (answeredCount == 0) {
            return 0.0;
        }

        double percentage =
                answerCount * 100.0 / answeredCount;

        return Math.round(percentage * 10.0) / 10.0;
    }
}