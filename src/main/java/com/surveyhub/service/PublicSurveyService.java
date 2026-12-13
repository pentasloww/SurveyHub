package com.surveyhub.service;

import com.surveyhub.dto.PublicSurveyResponse;
import com.surveyhub.dto.QuestionResponse;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.model.Question;
import com.surveyhub.model.Survey;
import com.surveyhub.repository.QuestionOptionRepository;
import com.surveyhub.repository.QuestionRepository;
import com.surveyhub.repository.SurveyRepository;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PublicSurveyService {

    private final SurveyRepository surveyRepository;
    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository optionRepository;

    public PublicSurveyService() {
        this(
                new SurveyRepository(),
                new QuestionRepository(),
                new QuestionOptionRepository()
        );
    }

    public PublicSurveyService(
            SurveyRepository surveyRepository,
            QuestionRepository questionRepository,
            QuestionOptionRepository optionRepository
    ) {
        this.surveyRepository = surveyRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
    }

    public PublicSurveyResponse getPublishedSurvey(
            String shareToken
    ) throws SQLException {

        if (shareToken == null || shareToken.isBlank()) {
            throw new SurveyNotFoundException(
                    "Survey not found"
            );
        }

        Survey survey = surveyRepository
                .findByShareToken(shareToken)
                .filter(Survey::isPublished)
                .orElseThrow(() ->
                        new SurveyNotFoundException(
                                "Survey not found"
                        )
                );

        List<Question> questions =
                questionRepository.findBySurveyId(
                        survey.getId()
                );

        List<QuestionResponse> questionResponses =
                new ArrayList<>();

        for (Question question : questions) {

            questionResponses.add(
                    QuestionResponse.fromQuestion(
                            question,
                            optionRepository.findByQuestionId(
                                    question.getId()
                            )
                    )
            );
        }

        return new PublicSurveyResponse(
                survey.getTitle(),
                survey.getDescription(),
                questionResponses,
                survey.getSurveyMode()
        );
    }
}
