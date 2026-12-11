package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Question;
import com.surveyhub.model.QuestionType;
import com.surveyhub.model.Survey;
import com.surveyhub.model.User;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class QuestionRepositoryTest {

    private final QuestionRepository questionRepository =
            new QuestionRepository();

    private final SurveyRepository surveyRepository =
            new SurveyRepository();

    private final UserRepository userRepository =
            new UserRepository();

    private User testUser;
    private Survey testSurvey;

    @BeforeEach
    void setUp() throws SQLException {
        String unique = UUID.randomUUID()
                .toString().substring(0, 8);

        testUser = new User();
        testUser.setUsername("test_" + unique);
        testUser.setEmail("test_" + unique + "@example.com");
        testUser.setPasswordHash("test_hash");

        testUser = userRepository.save(testUser);

        testSurvey = new Survey();
        testSurvey.setUserId(testUser.getId());
        testSurvey.setTitle("Test survey");
        testSurvey.setDescription("Test description");
        testSurvey.setShareToken(UUID.randomUUID().toString());
        testSurvey.setPublished(false);

        testSurvey = surveyRepository.save(testSurvey);
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (testUser == null || testUser.getId() == null) {
            return;
        }

        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection connection =
                     DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, testUser.getId());
            statement.executeUpdate();
        }
    }

    @Test
    void shouldSaveSingleChoiceQuestion()
            throws SQLException {

        Question question = createQuestion(
                QuestionType.SINGLE_CHOICE, 0
        );

        assertNotNull(question.getId());

        Question saved = questionRepository
                .findById(question.getId())
                .orElseThrow();

        assertEquals(QuestionType.SINGLE_CHOICE,
                saved.getQuestionType());
        assertEquals(testSurvey.getId(), saved.getSurveyId());
    }

    @Test
    void shouldSaveMultipleChoiceQuestion()
            throws SQLException {

        Question question = createQuestion(
                QuestionType.MULTIPLE_CHOICE, 0
        );

        Question saved = questionRepository
                .findById(question.getId())
                .orElseThrow();

        assertEquals(QuestionType.MULTIPLE_CHOICE,
                saved.getQuestionType());
    }

    @Test
    void shouldSaveTextQuestion() throws SQLException {
        Question question = createQuestion(
                QuestionType.TEXT, 0
        );

        Question saved = questionRepository
                .findById(question.getId())
                .orElseThrow();

        assertEquals(QuestionType.TEXT,
                saved.getQuestionType());
    }

    @Test
    void shouldFindQuestionById() throws SQLException {
        Question question = createQuestion(
                QuestionType.TEXT, 0
        );

        Question found = questionRepository
                .findById(question.getId())
                .orElseThrow();

        assertEquals(question.getId(), found.getId());
        assertEquals(question.getQuestionText(),
                found.getQuestionText());
        assertTrue(found.isRequired());
        assertEquals(0, found.getPosition());
    }

    @Test
    void shouldFindQuestionsInCorrectOrder()
            throws SQLException {

        Question third = createQuestion(
                QuestionType.TEXT, 2
        );

        Question first = createQuestion(
                QuestionType.SINGLE_CHOICE, 0
        );

        Question second = createQuestion(
                QuestionType.MULTIPLE_CHOICE, 1
        );

        List<Question> questions = questionRepository
                .findBySurveyId(testSurvey.getId());

        assertEquals(3, questions.size());
        assertEquals(first.getId(), questions.get(0).getId());
        assertEquals(second.getId(), questions.get(1).getId());
        assertEquals(third.getId(), questions.get(2).getId());
    }

    @Test
    void shouldUpdateQuestion() throws SQLException {
        Question question = createQuestion(
                QuestionType.TEXT, 0
        );

        question.setQuestionText("Updated question");
        question.setQuestionType(QuestionType.SINGLE_CHOICE);
        question.setRequired(false);

        assertTrue(questionRepository.update(question));

        Question updated = questionRepository
                .findById(question.getId())
                .orElseThrow();

        assertEquals("Updated question",
                updated.getQuestionText());

        assertEquals(QuestionType.SINGLE_CHOICE,
                updated.getQuestionType());

        assertFalse(updated.isRequired());
    }

    @Test
    void shouldDeleteQuestion() throws SQLException {
        Question question = createQuestion(
                QuestionType.TEXT, 0
        );

        assertTrue(questionRepository.delete(
                question.getId(), testSurvey.getId()
        ));

        assertTrue(questionRepository
                .findById(question.getId())
                .isEmpty());
    }

    @Test
    void shouldReturnEmptyForUnknownQuestion()
            throws SQLException {

        assertTrue(questionRepository
                .findById(-1L)
                .isEmpty());
    }

    @Test
    void shouldRejectOperationsWithWrongSurveyId()
            throws SQLException {

        Question question = createQuestion(
                QuestionType.TEXT, 0
        );

        question.setSurveyId(-1L);
        question.setQuestionText("Invalid update");

        assertFalse(questionRepository.update(question));

        assertFalse(questionRepository.delete(
                question.getId(), -1L
        ));

        Question unchanged = questionRepository
                .findById(question.getId())
                .orElseThrow();

        assertEquals("Test question",
                unchanged.getQuestionText());

        assertEquals(testSurvey.getId(),
                unchanged.getSurveyId());
    }

    @Test
    void shouldRejectDuplicateQuestionPosition()
            throws SQLException {

        createQuestion(QuestionType.TEXT, 0);

        assertThrows(SQLException.class, () ->
                createQuestion(QuestionType.TEXT, 0)
        );

        assertEquals(1, questionRepository
                .findBySurveyId(testSurvey.getId())
                .size());
    }

    private Question createQuestion(
            QuestionType type, int position
    ) throws SQLException {

        Question question = new Question();

        question.setSurveyId(testSurvey.getId());
        question.setQuestionText("Test question");
        question.setQuestionType(type);
        question.setRequired(true);
        question.setPosition(position);

        return questionRepository.save(question);
    }
}