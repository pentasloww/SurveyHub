package com.surveyhub.service;

import com.surveyhub.dto.QuestionRequest;
import com.surveyhub.dto.QuestionResponse;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Question;
import com.surveyhub.repository.QuestionEditorRepository;
import com.surveyhub.repository.QuestionOptionRepository;
import com.surveyhub.repository.QuestionRepository;
import com.surveyhub.repository.SurveyRepository;
import com.surveyhub.util.QuestionValidator;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuestionService {

    private final SurveyRepository surveyRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;
    private final QuestionEditorRepository editorRepository;

    public QuestionService() {
        this(
                new SurveyRepository(),
                new QuestionRepository(),
                new QuestionOptionRepository(),
                new QuestionEditorRepository()
        );
    }

    public QuestionService(
            SurveyRepository surveyRepository,
            QuestionRepository questionRepository,
            QuestionOptionRepository optionRepository,
            QuestionEditorRepository editorRepository) {

        this.surveyRepository = surveyRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.editorRepository = editorRepository;
    }

    public List<QuestionResponse> getQuestions(
            Long userId,
            Long surveyId) throws SQLException {

        checkOwnership(userId, surveyId);

        List<Question> questions =
                questionRepository.findBySurveyId(surveyId);

        List<QuestionResponse> result = new ArrayList<>();

        for (Question question : questions) {
            result.add(toResponse(question));
        }

        return result;
    }

    public QuestionResponse getQuestion(
            Long userId,
            Long surveyId,
            Long questionId) throws SQLException {

        checkOwnership(userId, surveyId);

        Question question =
                findQuestion(surveyId, questionId);

        return toResponse(question);
    }

    public QuestionResponse createQuestion(
            Long userId,
            Long surveyId,
            QuestionRequest request) throws SQLException {

        checkOwnership(userId, surveyId);

        QuestionValidator.validate(request);

        Long questionId = editorRepository.create(
                userId,
                surveyId,
                request
        );

        return toResponse(
                findQuestion(surveyId, questionId)
        );
    }

    public QuestionResponse updateQuestion(
            Long userId,
            Long surveyId,
            Long questionId,
            QuestionRequest request) throws SQLException {

        checkOwnership(userId, surveyId);

        findQuestion(surveyId, questionId);

        QuestionValidator.validate(request);

        editorRepository.update(
                userId,
                surveyId,
                questionId,
                request
        );

        return toResponse(
                findQuestion(surveyId, questionId)
        );
    }

    public void deleteQuestion(
            Long userId,
            Long surveyId,
            Long questionId) throws SQLException {

        checkOwnership(userId, surveyId);

        findQuestion(surveyId, questionId);

        editorRepository.delete(
                userId,
                surveyId,
                questionId
        );
    }

    private void checkOwnership(
            Long userId,
            Long surveyId) throws SQLException {

        if (userId == null || userId <= 0) {
            throw new ValidationException(
                    "Invalid user ID");
        }

        if (surveyId == null || surveyId <= 0) {
            throw new ValidationException(
                    "Invalid survey ID");
        }

        surveyRepository.findById(surveyId)
                .filter(survey ->
                        userId.equals(survey.getUserId()))
                .orElseThrow(() ->
                        new SurveyNotFoundException(
                                "Survey not found"));
    }

    private Question findQuestion(
            Long surveyId,
            Long questionId) throws SQLException {

        if (questionId == null || questionId <= 0) {
            throw new ValidationException(
                    "Invalid question ID");
        }

        return questionRepository.findById(questionId)
                .filter(question ->
                        surveyId.equals(question.getSurveyId()))
                .orElseThrow(() ->
                        new SurveyNotFoundException(
                                "Question not found"));
    }

    private QuestionResponse toResponse(
            Question question) throws SQLException {

        return QuestionResponse.fromOwnedQuestion(
                question,
                optionRepository.findByQuestionId(
                        question.getId())
        );
    }
}
