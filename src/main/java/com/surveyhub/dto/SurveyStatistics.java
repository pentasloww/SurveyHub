package com.surveyhub.dto;

import java.util.List;

public record SurveyStatistics(
        Long surveyId,
        String title,
        String description,
        boolean published,
        long totalResponses,
        int totalQuestions,
        List<QuestionStatistics> questions
) {
}