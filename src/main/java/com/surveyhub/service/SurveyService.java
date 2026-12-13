package com.surveyhub.service;

import com.surveyhub.dto.CreateSurveyRequest;
import com.surveyhub.dto.UpdateSurveyRequest;
import com.surveyhub.dto.SurveyResponse;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.model.Survey;
import com.surveyhub.model.SurveyMode;
import com.surveyhub.repository.QuestionRepository;
import com.surveyhub.repository.ResponseRepository;
import com.surveyhub.repository.SurveyRepository;
import com.surveyhub.util.SurveyValidator;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SurveyService {

    private final SurveyRepository surveyRepository;
    private final ResponseRepository responseRepository;
    private final QuestionRepository questionRepository;

    public SurveyService() {
        this(
                new SurveyRepository(),
                new ResponseRepository(),
                new QuestionRepository()
        );
    }

    public SurveyService(SurveyRepository surveyRepository) {
        this(
                surveyRepository,
                new ResponseRepository(),
                new QuestionRepository()
        );
    }

    public SurveyService(
            SurveyRepository surveyRepository,
            ResponseRepository responseRepository) {

        this(
                surveyRepository,
                responseRepository,
                new QuestionRepository()
        );
    }

    public SurveyService(
            SurveyRepository surveyRepository,
            ResponseRepository responseRepository,
            QuestionRepository questionRepository) {

        this.surveyRepository = surveyRepository;
        this.responseRepository = responseRepository;
        this.questionRepository = questionRepository;
    }

    public SurveyResponse createSurvey(
            Long userId,
            CreateSurveyRequest request) throws SQLException {

        validateUserId(userId);
        SurveyValidator.validateCreation(request);
        if (request.getSurveyMode() == null) {
            throw new ValidationException("Invalid survey mode");
        }

        Survey survey = new Survey();

        survey.setUserId(userId);
        survey.setTitle(request.getTitle().trim());
        survey.setDescription(normalizeDescription(
                request.getDescription()));

        survey.setShareToken(generateShareToken());
        survey.setPublished(false);
        survey.setSurveyMode(request.getSurveyMode());

        Survey savedSurvey = surveyRepository.save(survey);

        return SurveyResponse.fromSurvey(savedSurvey, 0);
    }

    public List<SurveyResponse> getUserSurveys(
            Long userId) throws SQLException {

        validateUserId(userId);

        List<Survey> surveys =
                surveyRepository.findByUserId(userId);

        List<SurveyResponse> result = new ArrayList<>();

        for (Survey survey : surveys) {

            long responseCount =
                    responseRepository.countBySurveyId(
                            survey.getId());

            result.add(
                    SurveyResponse.fromSurvey(
                            survey, responseCount));
        }

        return result;
    }

    public SurveyResponse getSurvey(
            Long userId,
            Long surveyId) throws SQLException {

        Survey survey = findOwnedSurvey(userId, surveyId);

        long responseCount =
                responseRepository.countBySurveyId(surveyId);

        return SurveyResponse.fromSurvey(
                survey, responseCount);
    }

    public SurveyResponse updateSurvey(
            Long userId,
            Long surveyId,
            UpdateSurveyRequest request) throws SQLException {

        Survey survey = findOwnedSurvey(userId, surveyId);

        if (request == null) {
            throw new ValidationException(
                    "Survey data is required");
        }

        SurveyValidator.validateTitle(request.getTitle());
        SurveyValidator.validateDescription(
                request.getDescription());

        survey.setTitle(request.getTitle().trim());
        survey.setDescription(normalizeDescription(
                request.getDescription()));

        boolean updated = surveyRepository.update(survey);

        if (!updated) {
            throw new SurveyNotFoundException(
                    "Survey not found");
        }

        long responseCount =
                responseRepository.countBySurveyId(surveyId);

        return SurveyResponse.fromSurvey(
                survey, responseCount);
    }

    public void deleteSurvey(
            Long userId,
            Long surveyId) throws SQLException {

        findOwnedSurvey(userId, surveyId);

        boolean deleted =
                surveyRepository.delete(surveyId, userId);

        if (!deleted) {
            throw new SurveyNotFoundException(
                    "Survey not found");
        }
    }

    public SurveyResponse publishSurvey(
            Long userId,
            Long surveyId) throws SQLException {

        Survey survey = findOwnedSurvey(userId, surveyId);

        // Temporary guard until authenticated test submission is implemented.
        if (survey.getSurveyMode() == SurveyMode.TEST) {
            throw new ValidationException("Test publishing is not enabled yet");
        }
        if (questionRepository.findBySurveyId(surveyId).isEmpty()) {
            throw new ValidationException(
                    "Cannot publish a survey without questions");
        }

        return changePublicationStatus(survey, true);
    }

    public SurveyResponse unpublishSurvey(
            Long userId,
            Long surveyId) throws SQLException {

        Survey survey = findOwnedSurvey(userId, surveyId);

        return changePublicationStatus(survey, false);
    }

    private SurveyResponse changePublicationStatus(
            Survey survey,
            boolean published) throws SQLException {

        boolean updated =
                surveyRepository.updatePublishedStatus(
                        survey.getId(),
                        survey.getUserId(),
                        published
                );

        if (!updated) {
            throw new SurveyNotFoundException(
                    "Survey not found");
        }

        survey.setPublished(published);

        long responseCount =
                responseRepository.countBySurveyId(
                        survey.getId());

        return SurveyResponse.fromSurvey(
                survey, responseCount);
    }

    private Survey findOwnedSurvey(
            Long userId,
            Long surveyId) throws SQLException {

        validateUserId(userId);

        if (surveyId == null || surveyId <= 0) {
            throw new ValidationException(
                    "Invalid survey ID");
        }

        return surveyRepository.findById(surveyId)
                .filter(survey ->
                        userId.equals(survey.getUserId()))
                .orElseThrow(() ->
                        new SurveyNotFoundException(
                                "Survey not found"));
    }

    private String normalizeDescription(String description) {
        return description == null
                ? null
                : description.trim();
    }

    private void validateUserId(Long userId) {

        if (userId == null || userId <= 0) {
            throw new ValidationException("Invalid user ID");
        }
    }

    private String generateShareToken() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "");
    }
}
