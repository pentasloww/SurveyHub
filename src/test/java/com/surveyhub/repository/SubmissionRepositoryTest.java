package com.surveyhub.repository;

import com.surveyhub.config.DatabaseConnection;
import com.surveyhub.model.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SubmissionRepositoryTest {

    private final UserRepository userRepository =
            new UserRepository();

    private final SurveyRepository surveyRepository =
            new SurveyRepository();

    private final QuestionRepository questionRepository =
            new QuestionRepository();

    private final QuestionOptionRepository optionRepository =
            new QuestionOptionRepository();

    private final ResponseRepository responseRepository =
            new ResponseRepository();

    private final AnswerRepository answerRepository =
            new AnswerRepository();

    private final SubmissionRepository submissionRepository =
            new SubmissionRepository();

    private User testUser;
    private Survey testSurvey;
    private Question choiceQuestion;
    private Question textQuestion;
    private QuestionOption testOption;

    @BeforeEach
    void setUp() throws SQLException {

        String uniqueId = UUID.randomUUID()
                .toString().substring(0, 8);

        testUser = new User();
        testUser.setUsername("submission_" + uniqueId);
        testUser.setEmail(uniqueId + "@test.com");
        testUser.setPasswordHash("test_password_hash");

        userRepository.save(testUser);

        testSurvey = new Survey();
        testSurvey.setUserId(testUser.getId());
        testSurvey.setTitle("Submission test survey");
        testSurvey.setDescription("Transaction test");
        testSurvey.setShareToken(UUID.randomUUID().toString());
        testSurvey.setPublished(true);

        surveyRepository.save(testSurvey);

        choiceQuestion = createQuestion(
                QuestionType.SINGLE_CHOICE, 0
        );

        textQuestion = createQuestion(
                QuestionType.TEXT, 1
        );

        testOption = new QuestionOption();
        testOption.setQuestionId(choiceQuestion.getId());
        testOption.setOptionText("Java");
        testOption.setPosition(0);

        optionRepository.save(testOption);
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

    private Question createQuestion(
            QuestionType type, int position
    ) throws SQLException {

        Question question = new Question();

        question.setSurveyId(testSurvey.getId());
        question.setQuestionText("Test question " + position);
        question.setQuestionType(type);
        question.setRequired(true);
        question.setPosition(position);

        return questionRepository.save(question);
    }

    private Answer createAnswer(
            Long questionId,
            Long optionId,
            String text
    ) {

        Answer answer = new Answer();

        answer.setQuestionId(questionId);
        answer.setOptionId(optionId);
        answer.setAnswerText(text);

        return answer;
    }

    private List<Answer> createValidAnswers() {

        return List.of(
                createAnswer(
                        choiceQuestion.getId(),
                        testOption.getId(),
                        null
                ),
                createAnswer(
                        textQuestion.getId(),
                        null,
                        "My survey answer"
                )
        );
    }

    @Test
    void shouldSaveCompleteSubmission()
            throws SQLException {

        Response response =
                submissionRepository.saveSubmission(
                        testSurvey.getId(),
                        createValidAnswers()
                );

        assertNotNull(response.getId());
        assertNotNull(response.getSubmittedAt());

        assertEquals(
                testSurvey.getId(),
                response.getSurveyId()
        );

        assertTrue(
                responseRepository.findById(
                        response.getId()
                ).isPresent()
        );

        assertEquals(
                2,
                answerRepository.findByResponseId(
                        response.getId()
                ).size()
        );
    }

    @Test
    void shouldSaveCorrectAnswerValues()
            throws SQLException {

        Response response =
                submissionRepository.saveSubmission(
                        testSurvey.getId(),
                        createValidAnswers()
                );

        List<Answer> answers =
                answerRepository.findByResponseId(
                        response.getId()
                );

        assertEquals(2, answers.size());

        Answer choiceAnswer = answers.get(0);
        Answer textAnswer = answers.get(1);

        assertEquals(
                choiceQuestion.getId(),
                choiceAnswer.getQuestionId()
        );

        assertEquals(
                testOption.getId(),
                choiceAnswer.getOptionId()
        );

        assertNull(choiceAnswer.getAnswerText());

        assertEquals(
                textQuestion.getId(),
                textAnswer.getQuestionId()
        );

        assertNull(textAnswer.getOptionId());

        assertEquals(
                "My survey answer",
                textAnswer.getAnswerText()
        );

        assertTrue(answers.stream().allMatch(
                answer -> response.getId()
                        .equals(answer.getResponseId())
        ));
    }

    @Test
    void shouldRollbackWhenAnswerIsInvalid()
            throws SQLException {

        Answer validAnswer = createAnswer(
                choiceQuestion.getId(),
                testOption.getId(),
                null
        );

        Answer invalidAnswer = createAnswer(
                textQuestion.getId(),
                null,
                null
        );

        assertThrows(SQLException.class, () ->
                submissionRepository.saveSubmission(
                        testSurvey.getId(),
                        List.of(validAnswer, invalidAnswer)
                )
        );

        assertEquals(
                0L,
                responseRepository.countBySurveyId(
                        testSurvey.getId()
                )
        );

        assertTrue(
                answerRepository.findByQuestionId(
                        choiceQuestion.getId()
                ).isEmpty()
        );

        assertTrue(
                answerRepository.findByQuestionId(
                        textQuestion.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldRollbackWhenQuestionDoesNotExist()
            throws SQLException {

        Answer validAnswer = createAnswer(
                choiceQuestion.getId(),
                testOption.getId(),
                null
        );

        Answer invalidAnswer = createAnswer(
                -1L,
                null,
                "Invalid question"
        );

        assertThrows(SQLException.class, () ->
                submissionRepository.saveSubmission(
                        testSurvey.getId(),
                        List.of(validAnswer, invalidAnswer)
                )
        );

        assertEquals(
                0L,
                responseRepository.countBySurveyId(
                        testSurvey.getId()
                )
        );

        assertEquals(
                0L,
                answerRepository.countByOptionId(
                        testOption.getId()
                )
        );
    }

    @Test
    void shouldRejectSubmissionForUnknownSurvey() {

        assertThrows(SQLException.class, () ->
                submissionRepository.saveSubmission(
                        -1L,
                        createValidAnswers()
                )
        );
    }

    @Test
    void shouldSaveMultipleIndependentSubmissions()
            throws SQLException {

        Response first =
                submissionRepository.saveSubmission(
                        testSurvey.getId(),
                        createValidAnswers()
                );

        Response second =
                submissionRepository.saveSubmission(
                        testSurvey.getId(),
                        createValidAnswers()
                );

        assertNotEquals(first.getId(), second.getId());

        assertEquals(
                2L,
                responseRepository.countBySurveyId(
                        testSurvey.getId()
                )
        );

        assertEquals(
                2,
                answerRepository.findByResponseId(
                        first.getId()
                ).size()
        );

        assertEquals(
                2,
                answerRepository.findByResponseId(
                        second.getId()
                ).size()
        );

        assertEquals(
                2L,
                answerRepository.countByOptionId(
                        testOption.getId()
                )
        );
    }

    @Test
    void shouldPreservePreviousSubmissionAfterRollback()
            throws SQLException {

        Response validResponse =
                submissionRepository.saveSubmission(
                        testSurvey.getId(),
                        createValidAnswers()
                );

        Answer invalidAnswer = createAnswer(
                textQuestion.getId(),
                null,
                null
        );

        assertThrows(SQLException.class, () ->
                submissionRepository.saveSubmission(
                        testSurvey.getId(),
                        List.of(invalidAnswer)
                )
        );

        assertEquals(
                1L,
                responseRepository.countBySurveyId(
                        testSurvey.getId()
                )
        );

        assertTrue(
                responseRepository.findById(
                        validResponse.getId()
                ).isPresent()
        );

        assertEquals(
                2,
                answerRepository.findByResponseId(
                        validResponse.getId()
                ).size()
        );
    }
}