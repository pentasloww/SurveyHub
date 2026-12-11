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

class AnswerRepositoryTest {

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

    private User testUser;
    private Survey testSurvey;
    private Question choiceQuestion;
    private Question textQuestion;
    private Question multipleQuestion;
    private QuestionOption firstOption;
    private QuestionOption secondOption;
    private Response testResponse;

    @BeforeEach
    void setUp() throws SQLException {

        String uniqueId = UUID.randomUUID()
                .toString().substring(0, 8);

        testUser = new User();
        testUser.setUsername("answer_" + uniqueId);
        testUser.setEmail(uniqueId + "@test.com");
        testUser.setPasswordHash("test_password_hash");

        userRepository.save(testUser);

        testSurvey = new Survey();
        testSurvey.setUserId(testUser.getId());
        testSurvey.setTitle("Answer test survey");
        testSurvey.setDescription("Integration test");
        testSurvey.setShareToken(UUID.randomUUID().toString());
        testSurvey.setPublished(true);

        surveyRepository.save(testSurvey);

        choiceQuestion = createQuestion(
                QuestionType.SINGLE_CHOICE, 0
        );

        textQuestion = createQuestion(
                QuestionType.TEXT, 1
        );

        multipleQuestion = createQuestion(
                QuestionType.MULTIPLE_CHOICE, 2
        );

        firstOption = createOption(
                choiceQuestion.getId(), "Java", 0
        );

        secondOption = createOption(
                choiceQuestion.getId(), "Python", 1
        );

        testResponse = createResponse();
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

    private QuestionOption createOption(
            Long questionId, String text, int position
    ) throws SQLException {

        QuestionOption option = new QuestionOption();

        option.setQuestionId(questionId);
        option.setOptionText(text);
        option.setPosition(position);

        return optionRepository.save(option);
    }

    private Response createResponse() throws SQLException {

        Response response = new Response();

        response.setSurveyId(testSurvey.getId());

        return responseRepository.save(response);
    }

    private Answer createAnswer(
            Long responseId,
            Long questionId,
            Long optionId,
            String text
    ) throws SQLException {

        Answer answer = new Answer();

        answer.setResponseId(responseId);
        answer.setQuestionId(questionId);
        answer.setOptionId(optionId);
        answer.setAnswerText(text);

        return answerRepository.save(answer);
    }

    @Test
    void shouldSaveChoiceAnswer() throws SQLException {

        Answer answer = createAnswer(
                testResponse.getId(),
                choiceQuestion.getId(),
                firstOption.getId(),
                null
        );

        assertNotNull(answer.getId());

        List<Answer> answers =
                answerRepository.findByResponseId(
                        testResponse.getId()
                );

        assertEquals(1, answers.size());
        assertEquals(answer.getId(), answers.get(0).getId());
        assertEquals(firstOption.getId(),
                answers.get(0).getOptionId());
        assertNull(answers.get(0).getAnswerText());
    }

    @Test
    void shouldSaveTextAnswer() throws SQLException {

        Answer answer = createAnswer(
                testResponse.getId(),
                textQuestion.getId(),
                null,
                "My text answer"
        );

        assertNotNull(answer.getId());

        List<Answer> answers =
                answerRepository.findByResponseId(
                        testResponse.getId()
                );

        assertEquals(1, answers.size());
        assertEquals(answer.getId(), answers.get(0).getId());
        assertNull(answers.get(0).getOptionId());
        assertEquals("My text answer",
                answers.get(0).getAnswerText());
    }

    @Test
    void shouldSaveMultipleChoiceAnswers()
            throws SQLException {

        QuestionOption optionOne = createOption(
                multipleQuestion.getId(), "HTML", 0
        );

        QuestionOption optionTwo = createOption(
                multipleQuestion.getId(), "CSS", 1
        );

        createAnswer(
                testResponse.getId(),
                multipleQuestion.getId(),
                optionOne.getId(),
                null
        );

        createAnswer(
                testResponse.getId(),
                multipleQuestion.getId(),
                optionTwo.getId(),
                null
        );

        List<Answer> answers =
                answerRepository.findByQuestionId(
                        multipleQuestion.getId()
                );

        assertEquals(2, answers.size());
        assertEquals(optionOne.getId(),
                answers.get(0).getOptionId());
        assertEquals(optionTwo.getId(),
                answers.get(1).getOptionId());
    }

    @Test
    void shouldFindAnswersByResponseId()
            throws SQLException {

        Answer first = createAnswer(
                testResponse.getId(),
                choiceQuestion.getId(),
                firstOption.getId(),
                null
        );

        Answer second = createAnswer(
                testResponse.getId(),
                textQuestion.getId(),
                null,
                "Test answer"
        );

        List<Answer> answers =
                answerRepository.findByResponseId(
                        testResponse.getId()
                );

        assertEquals(2, answers.size());
        assertEquals(first.getId(), answers.get(0).getId());
        assertEquals(second.getId(), answers.get(1).getId());

        assertTrue(answers.stream().allMatch(
                answer -> answer.getResponseId()
                        .equals(testResponse.getId())
        ));
    }

    @Test
    void shouldFindAnswersByQuestionId()
            throws SQLException {

        Response secondResponse = createResponse();

        createAnswer(
                testResponse.getId(),
                choiceQuestion.getId(),
                firstOption.getId(),
                null
        );

        createAnswer(
                secondResponse.getId(),
                choiceQuestion.getId(),
                secondOption.getId(),
                null
        );

        createAnswer(
                testResponse.getId(),
                textQuestion.getId(),
                null,
                "Another answer"
        );

        List<Answer> answers =
                answerRepository.findByQuestionId(
                        choiceQuestion.getId()
                );

        assertEquals(2, answers.size());

        assertTrue(answers.stream().allMatch(
                answer -> answer.getQuestionId()
                        .equals(choiceQuestion.getId())
        ));
    }

    @Test
    void shouldCountAnswersByOptionId()
            throws SQLException {

        Response secondResponse = createResponse();
        Response thirdResponse = createResponse();

        createAnswer(
                testResponse.getId(),
                choiceQuestion.getId(),
                firstOption.getId(),
                null
        );

        createAnswer(
                secondResponse.getId(),
                choiceQuestion.getId(),
                firstOption.getId(),
                null
        );

        createAnswer(
                thirdResponse.getId(),
                choiceQuestion.getId(),
                secondOption.getId(),
                null
        );

        assertEquals(2L,
                answerRepository.countByOptionId(
                        firstOption.getId()
                ));

        assertEquals(1L,
                answerRepository.countByOptionId(
                        secondOption.getId()
                ));
    }

    @Test
    void shouldReturnZeroForUnusedOption()
            throws SQLException {

        assertEquals(0L,
                answerRepository.countByOptionId(
                        firstOption.getId()
                ));
    }

    @Test
    void shouldReturnEmptyListsWhenNoAnswersExist()
            throws SQLException {

        assertTrue(
                answerRepository.findByResponseId(
                        testResponse.getId()
                ).isEmpty()
        );

        assertTrue(
                answerRepository.findByQuestionId(
                        textQuestion.getId()
                ).isEmpty()
        );
    }

    @Test
    void shouldRejectAnswerWithoutOptionAndText() {

        assertThrows(SQLException.class, () ->
                createAnswer(
                        testResponse.getId(),
                        choiceQuestion.getId(),
                        null,
                        null
                )
        );
    }

    @Test
    void shouldRejectAnswerWithBothOptionAndText() {

        assertThrows(SQLException.class, () ->
                createAnswer(
                        testResponse.getId(),
                        choiceQuestion.getId(),
                        firstOption.getId(),
                        "Invalid answer"
                )
        );
    }

    @Test
    void shouldSeparateAnswersByResponse()
            throws SQLException {

        Response secondResponse = createResponse();

        createAnswer(
                testResponse.getId(),
                textQuestion.getId(),
                null,
                "First response"
        );

        createAnswer(
                secondResponse.getId(),
                textQuestion.getId(),
                null,
                "Second response"
        );

        List<Answer> firstAnswers =
                answerRepository.findByResponseId(
                        testResponse.getId()
                );

        List<Answer> secondAnswers =
                answerRepository.findByResponseId(
                        secondResponse.getId()
                );

        assertEquals(1, firstAnswers.size());
        assertEquals(1, secondAnswers.size());

        assertEquals("First response",
                firstAnswers.get(0).getAnswerText());

        assertEquals("Second response",
                secondAnswers.get(0).getAnswerText());
    }

    @Test
    void shouldDeleteAnswersWhenSurveyIsDeleted()
            throws SQLException {

        createAnswer(
                testResponse.getId(),
                choiceQuestion.getId(),
                firstOption.getId(),
                null
        );

        assertTrue(
                surveyRepository.delete(
                        testSurvey.getId(),
                        testUser.getId()
                )
        );

        assertTrue(
                answerRepository.findByResponseId(
                        testResponse.getId()
                ).isEmpty()
        );

        assertEquals(0L,
                answerRepository.countByOptionId(
                        firstOption.getId()
                ));
    }
}