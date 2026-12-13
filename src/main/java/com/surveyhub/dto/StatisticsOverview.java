package com.surveyhub.dto;

import com.surveyhub.util.StatisticsMetrics;

public record StatisticsOverview(
        long totalSurveys,
        long publishedSurveys,
        long totalResponses,
        long totalAnsweredQuestions,
        long possibleAnswers,
        double averageResponsesPerSurvey,
        double averageAnsweredQuestions,
        double completionRate
) {
    public StatisticsOverview(long totalSurveys, long publishedSurveys,
                              long totalResponses, long totalAnsweredQuestions,
                              long possibleAnswers) {
        this(totalSurveys, publishedSurveys, totalResponses, totalAnsweredQuestions,
                possibleAnswers,
                StatisticsMetrics.average(totalResponses, totalSurveys),
                StatisticsMetrics.average(totalAnsweredQuestions, totalResponses),
                StatisticsMetrics.completionRate(totalAnsweredQuestions, possibleAnswers));
    }
}
