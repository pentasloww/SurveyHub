package com.surveyhub.dto;

import com.surveyhub.model.SurveyMode;

import java.util.List;

public record PublicSurveyResponse(
        String title,
        String description,
        List<QuestionResponse> questions,
        SurveyMode surveyMode
) {
    public PublicSurveyResponse(String title, String description,
                                List<QuestionResponse> questions) {
        this(title, description, questions, SurveyMode.SURVEY);
    }
}
