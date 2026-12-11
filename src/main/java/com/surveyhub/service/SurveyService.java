package com.surveyhub.service;

import com.surveyhub.dto.CreateSurveyRequest;
import com.surveyhub.dto.SurveyResponse;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Survey;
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

    public SurveyService() {
        this(new SurveyRepository(), new ResponseRepository());
    }

    public SurveyService(SurveyRepository surveyRepository) {
        this(surveyRepository, new ResponseRepository());
    }

    public SurveyService(
            SurveyRepository surveyRepository,
            ResponseRepository responseRepository) {

        this.surveyRepository = surveyRepository;
        this.responseRepository = responseRepository;
    }

    public SurveyResponse createSurvey(
            Long userId,
            CreateSurveyRequest request) throws SQLException {

        validateUserId(userId);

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

    public List<SurveyResponse> getUserSurveys(
            Long userId) throws SQLException {

        validateUserId(userId);

        List<Survey> surveys =
                surveyRepository.findByUserId(userId);

        List<SurveyResponse> result = new ArrayList<>();

        for (Survey survey : surveys) {

            long responseCount =
                    responseRepository.countBySurveyId(
                            survey.getId()
                    );

            result.add(
                    SurveyResponse.fromSurvey(
                            survey, responseCount
                    )
            );
        }

        return result;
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