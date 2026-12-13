package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.dto.SurveyStatistics;
import com.surveyhub.dto.QuestionStatistics;
import com.surveyhub.exception.SurveyNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class StatisticsRepositoryTest {

    private StatisticsRepository repository;

    private Long userId;
    private Long surveyId;
    private Long questionId;
    private Long firstOptionId;
    private Long secondOptionId;

    @BeforeEach
    void setUp() throws SQLException {

        repository = new StatisticsRepository();

        String unique = UUID.randomUUID()
                .toString().replace("-", "");

        userId = insert(
                """
                INSERT INTO users
                (username, email, password_hash)
                VALUES (?, ?, ?)
                RETURNING id
                """,
                "test_" + unique,
                unique + "@example.com",
                "test_hash"
        );

        surveyId = insert(
                """
                INSERT INTO surveys
                (user_id, title, description, share_token, published)
                VALUES (?, ?, ?, ?, TRUE)
                RETURNING id
                """,
                userId,
                "Statistics test",
                "Test description",
                unique
        );

        questionId = insert(
                """
                INSERT INTO questions
                (survey_id, question_text, question_type,
                 required, position)
                VALUES (?, ?, ?, FALSE, 0)
                RETURNING id
                """,
                surveyId,
                "Choose options",
                "MULTIPLE_CHOICE"
        );

        firstOptionId = insert(
                """
                INSERT INTO question_options
                (question_id, option_text, position)
                VALUES (?, ?, 0)
                RETURNING id
                """,
                questionId,
                "Java"
        );

        secondOptionId = insert(
                """
                INSERT INTO question_options
                (question_id, option_text, position)
                VALUES (?, ?, 1)
                RETURNING id
                """,
                questionId,
                "Python"
        );
    }

    @AfterEach
    void tearDown() throws SQLException {

        if (userId == null) {
            return;
        }

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                             "DELETE FROM users WHERE id = ?"
                     )) {

            statement.setLong(1, userId);
            statement.executeUpdate();
        }
    }

    @Test
    void shouldReturnSurveyWithoutResponses()
            throws SQLException {

        SurveyStatistics statistics =
                repository.getStatistics(surveyId, userId);

        assertEquals(0, statistics.totalResponses());
        assertEquals(1, statistics.totalQuestions());

        QuestionStatistics question =
                statistics.questions().get(0);

        assertEquals(0, question.answeredCount());
        assertEquals(0, question.skippedCount());

        assertEquals(2, question.options().size());

        assertEquals(
                0.0,
                question.options().get(0).percentage()
        );
    }

    @Test
    void shouldCalculateOptionPercentages()
            throws SQLException {

        Long firstResponse = createResponse();
        Long secondResponse = createResponse();

        addOptionAnswer(firstResponse, firstOptionId);
        addOptionAnswer(secondResponse, secondOptionId);

        SurveyStatistics statistics =
                repository.getStatistics(surveyId, userId);

        QuestionStatistics question =
                statistics.questions().get(0);

        assertEquals(2, statistics.totalResponses());
        assertEquals(2, question.answeredCount());

        assertEquals(
                50.0,
                question.options().get(0).percentage()
        );

        assertEquals(
                50.0,
                question.options().get(1).percentage()
        );
    }

    @Test
    void shouldCountMultipleChoiceRespondentOnce()
            throws SQLException {

        Long responseId = createResponse();

        addOptionAnswer(responseId, firstOptionId);
        addOptionAnswer(responseId, secondOptionId);

        SurveyStatistics statistics =
                repository.getStatistics(surveyId, userId);

        QuestionStatistics question =
                statistics.questions().get(0);

        assertEquals(1, statistics.totalResponses());
        assertEquals(1, question.answeredCount());

        assertEquals(
                100.0,
                question.options().get(0).percentage()
        );

        assertEquals(
                100.0,
                question.options().get(1).percentage()
        );
    }

    @Test
    void shouldCountSkippedQuestions()
            throws SQLException {

        Long responseId = createResponse();

        addOptionAnswer(responseId, firstOptionId);

        createResponse();

        SurveyStatistics statistics =
                repository.getStatistics(surveyId, userId);

        QuestionStatistics question =
                statistics.questions().get(0);

        assertEquals(2, statistics.totalResponses());
        assertEquals(1, question.answeredCount());
        assertEquals(1, question.skippedCount());

        assertEquals(
                100.0,
                question.options().get(0).percentage()
        );
    }

    @Test
    void shouldIncludeOptionsWithZeroVotes()
            throws SQLException {

        Long responseId = createResponse();

        addOptionAnswer(responseId, firstOptionId);

        SurveyStatistics statistics =
                repository.getStatistics(surveyId, userId);

        QuestionStatistics question =
                statistics.questions().get(0);

        assertEquals(
                0,
                question.options().get(1).answerCount()
        );

        assertEquals(
                0.0,
                question.options().get(1).percentage()
        );
    }

    @Test
    void shouldReturnTextAnswers()
            throws SQLException {

        Long textQuestionId = insert(
                """
                INSERT INTO questions
                (survey_id, question_text, question_type,
                 required, position)
                VALUES (?, ?, ?, FALSE, 1)
                RETURNING id
                """,
                surveyId,
                "Your opinion",
                "TEXT"
        );

        Long responseId = createResponse();

        insert(
                """
                INSERT INTO answers
                (response_id, question_id, answer_text)
                VALUES (?, ?, ?)
                RETURNING id
                """,
                responseId,
                textQuestionId,
                "Great survey"
        );

        SurveyStatistics statistics =
                repository.getStatistics(surveyId, userId);

        QuestionStatistics question =
                statistics.questions().get(1);

        assertEquals(2, statistics.totalQuestions());
        assertEquals(1, question.answeredCount());
        assertEquals(1, question.textAnswers().size());

        assertEquals(
                "Great survey",
                question.textAnswers().get(0)
        );
    }

    @Test
    void shouldRejectAccessFromAnotherUser() {

        assertThrows(
                SurveyNotFoundException.class,
                () -> repository.getStatistics(
                        surveyId,
                        userId + 1
                )
        );
    }

    @Test
    void shouldRejectUnknownSurvey() {

        assertThrows(
                SurveyNotFoundException.class,
                () -> repository.getStatistics(-1L, userId)
        );
    }

    @Test
    void shouldCalculateOverviewWithoutCountingMultipleChoicesTwice() throws SQLException {
        Long responseId = createResponse();
        addOptionAnswer(responseId, firstOptionId);
        addOptionAnswer(responseId, secondOptionId);
        createResponse();

        insert("""
                INSERT INTO surveys (user_id, title, share_token, published)
                VALUES (?, ?, ?, FALSE) RETURNING id
                """, userId, "Empty draft", UUID.randomUUID().toString());

        var overview = repository.getOverview(userId);
        assertEquals(2, overview.totalSurveys());
        assertEquals(1, overview.publishedSurveys());
        assertEquals(2, overview.totalResponses());
        assertEquals(1, overview.totalAnsweredQuestions());
        assertEquals(2, overview.possibleAnswers());
        assertEquals(1.0, overview.averageResponsesPerSurvey());
        assertEquals(0.5, overview.averageAnsweredQuestions());
        assertEquals(50.0, overview.completionRate());

        var statistics = repository.getStatistics(surveyId, userId);
        assertEquals(1, statistics.totalAnsweredQuestions());
        assertEquals(0.5, statistics.averageAnsweredQuestions());
        assertEquals(50.0, statistics.completionRate());
    }

    @Test
    void shouldReturnEmptyOverviewForUnknownOwner() throws SQLException {
        var overview = repository.getOverview(-1L);
        assertEquals(0, overview.totalSurveys());
        assertEquals(0, overview.totalResponses());
        assertEquals(0.0, overview.averageResponsesPerSurvey());
        assertEquals(0.0, overview.averageAnsweredQuestions());
        assertEquals(0.0, overview.completionRate());
    }

    private Long createResponse() throws SQLException {

        return insert(
                """
                INSERT INTO responses (survey_id)
                VALUES (?)
                RETURNING id
                """,
                surveyId
        );
    }

    private void addOptionAnswer(
            Long responseId,
            Long optionId
    ) throws SQLException {

        insert(
                """
                INSERT INTO answers
                (response_id, question_id, option_id)
                VALUES (?, ?, ?)
                RETURNING id
                """,
                responseId,
                questionId,
                optionId
        );
    }

    private Long insert(
            String sql,
            Object... parameters
    ) throws SQLException {

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {

                statement.setObject(
                        i + 1,
                        parameters[i]
                );
            }

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getLong("id");
                }

                throw new SQLException(
                        "Failed to insert test data"
                );
            }
        }
    }
}