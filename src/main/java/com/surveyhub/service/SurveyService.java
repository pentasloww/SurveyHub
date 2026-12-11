package com.surveyhub.service;

import com.surveyhub.dto.CreateSurveyRequest;
import com.surveyhub.dto.SurveyResponse;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Survey;
import com.surveyhub.repository.SurveyRepository;
import com.surveyhub.util.SurveyValidator;

import java.sql.SQLException;
import java.util.UUID;

public class SurveyService {

    private final SurveyRepository surveyRepository;

    public SurveyService() {
        this(new SurveyRepository());
    }

    public SurveyService(SurveyRepository surveyRepository) {
        this.surveyRepository = surveyRepository;
    }

    public SurveyResponse createSurvey(
            Long userId,
            CreateSurveyRequest request) throws SQLException {

        if (userId == null || userId <= 0) {
            throw new ValidationException("Invalid user ID");
        }

        SurveyValidator.validateCreation(request);

        Survey survey = new Survey();

        survey.setUserId(userId);
        survey.setTitle(request.getTitle().trim());

        String description = request.getDescription();

        survey.setDescription(
                description == null ? null : description.trim()
        );

        survey.setShareToken(generateShareToken());
        survey.setPublished(false);

        Survey savedSurvey = surveyRepository.save(survey);

        return SurveyResponse.fromSurvey(savedSurvey, 0);
    }

    private String generateShareToken() {
        return UUID.randomUUID()
                .toString()
                .replace("-", "");
    }
}