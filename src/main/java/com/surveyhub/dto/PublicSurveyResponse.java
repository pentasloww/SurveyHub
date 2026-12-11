package com.surveyhub.dto;

import java.util.List;

public record PublicSurveyResponse(
        String title,
        String description,
        List<QuestionResponse> questions
) {
}