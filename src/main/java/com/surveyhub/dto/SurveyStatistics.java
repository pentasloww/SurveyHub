package com.surveyhub.dto;

import com.surveyhub.util.StatisticsMetrics;

import java.util.List;

public record SurveyStatistics(
        Long surveyId,
        String title,
        String description,
        boolean published,
        long totalResponses,
        int totalQuestions,
        List<QuestionStatistics> questions,
        long totalAnsweredQuestions,
        double averageAnsweredQuestions,
        double completionRate
) {
    public SurveyStatistics(Long surveyId, String title, String description,
                            boolean published, long totalResponses,
                            int totalQuestions, List<QuestionStatistics> questions) {
        this(surveyId, title, description, published, totalResponses,
                totalQuestions, questions, countAnswered(questions));
    }

    private SurveyStatistics(Long surveyId, String title, String description,
                             boolean published, long totalResponses,
                             int totalQuestions, List<QuestionStatistics> questions,
                             long totalAnsweredQuestions) {
        this(surveyId, title, description, published, totalResponses,
                totalQuestions, questions, totalAnsweredQuestions,
                StatisticsMetrics.average(totalAnsweredQuestions, totalResponses),
                StatisticsMetrics.completionRate(totalAnsweredQuestions,
                        (double) totalResponses * totalQuestions));
    }

    private static long countAnswered(List<QuestionStatistics> questions) {
        return questions.stream().mapToLong(QuestionStatistics::answeredCount).sum();
    }
}
