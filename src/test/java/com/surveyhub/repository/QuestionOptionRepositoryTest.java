package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.Question;
import com.surveyhub.model.QuestionOption;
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

class QuestionOptionRepositoryTest {

    private final UserRepository userRepository =
            new UserRepository();

    private final SurveyRepository surveyRepository =
            new SurveyRepository();

    private final QuestionRepository questionRepository =
            new QuestionRepository();

    private final QuestionOptionRepository optionRepository =
            new QuestionOptionRepository();

    private User testUser;
    private Survey testSurvey;
    private Question testQuestion;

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

        testQuestion = new Question();
        testQuestion.setSurveyId(testSurvey.getId());
        testQuestion.setQuestionText("Test question");
        testQuestion.setQuestionType(QuestionType.SINGLE_CHOICE);
        testQuestion.setRequired(true);
        testQuestion.setPosition(0);

        testQuestion = questionRepository.save(testQuestion);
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
    void shouldSaveOption() throws SQLException {
        QuestionOption option = createOption("Java", 0);

        assertNotNull(option.getId());

        QuestionOption saved = optionRepository
                .findById(option.getId())
                .orElseThrow();

        assertEquals("Java", saved.getOptionText());
        assertEquals(testQuestion.getId(),
                saved.getQuestionId());
        assertEquals(0, saved.getPosition());
    }

    @Test
    void shouldFindOptionById() throws SQLException {
        QuestionOption option = createOption("Python", 0);

        QuestionOption found = optionRepository
                .findById(option.getId())
                .orElseThrow();

        assertEquals(option.getId(), found.getId());
        assertEquals("Python", found.getOptionText());
    }

    @Test
    void shouldFindOptionsInCorrectOrder()
            throws SQLException {

        QuestionOption third = createOption("C++", 2);
        QuestionOption first = createOption("Java", 0);
        QuestionOption second = createOption("Python", 1);

        List<QuestionOption> options = optionRepository
                .findByQuestionId(testQuestion.getId());

        assertEquals(3, options.size());
        assertEquals(first.getId(), options.get(0).getId());
        assertEquals(second.getId(), options.get(1).getId());
        assertEquals(third.getId(), options.get(2).getId());
    }

    @Test
    void shouldUpdateOption() throws SQLException {
        QuestionOption option = createOption("Java", 0);

        option.setOptionText("Java 21");

        assertTrue(optionRepository.update(option));

        QuestionOption updated = optionRepository
                .findById(option.getId())
                .orElseThrow();

        assertEquals("Java 21", updated.getOptionText());
        assertEquals(0, updated.getPosition());
    }

    @Test
    void shouldDeleteOption() throws SQLException {
        QuestionOption option = createOption("Java", 0);

        assertTrue(optionRepository.delete(
                option.getId(), testQuestion.getId()
        ));

        assertTrue(optionRepository
                .findById(option.getId())
                .isEmpty());
    }

    @Test
    void shouldReturnEmptyForUnknownOption()
            throws SQLException {

        assertTrue(optionRepository
                .findById(-1L)
                .isEmpty());
    }

    @Test
    void shouldReturnEmptyListForQuestionWithoutOptions()
            throws SQLException {

        assertTrue(optionRepository
                .findByQuestionId(testQuestion.getId())
                .isEmpty());
    }

    @Test
    void shouldRejectOperationsWithWrongQuestionId()
            throws SQLException {

        QuestionOption option = createOption("Java", 0);

        option.setQuestionId(-1L);
        option.setOptionText("Invalid update");

        assertFalse(optionRepository.update(option));

        assertFalse(optionRepository.delete(
                option.getId(), -1L
        ));

        QuestionOption unchanged = optionRepository
                .findById(option.getId())
                .orElseThrow();

        assertEquals("Java", unchanged.getOptionText());

        assertEquals(testQuestion.getId(),
                unchanged.getQuestionId());
    }

    @Test
    void shouldRejectDuplicateOptionPosition()
            throws SQLException {

        createOption("Java", 0);

        assertThrows(SQLException.class, () ->
                createOption("Python", 0)
        );

        assertEquals(1, optionRepository
                .findByQuestionId(testQuestion.getId())
                .size());
    }

    @Test
    void shouldDeleteOptionsWhenQuestionIsDeleted()
            throws SQLException {

        QuestionOption option = createOption("Java", 0);

        assertTrue(questionRepository.delete(
                testQuestion.getId(), testSurvey.getId()
        ));

        assertTrue(optionRepository
                .findById(option.getId())
                .isEmpty());
    }

    private QuestionOption createOption(
            String text, int position
    ) throws SQLException {

        QuestionOption option = new QuestionOption();

        option.setQuestionId(testQuestion.getId());
        option.setOptionText(text);
        option.setPosition(position);

        return optionRepository.save(option);
    }
}