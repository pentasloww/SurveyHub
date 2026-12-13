package com.surveyhub.util;

import com.surveyhub.dto.StatisticsOverview;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatisticsMetricsTest {
    @Test
    void shouldCalculateFractionalAverage() {
        assertEquals(2.5, StatisticsMetrics.average(5, 2));
    }

    @Test
    void shouldHandleEmptyData() {
        assertEquals(0.0, StatisticsMetrics.average(0, 0));
        assertEquals(0.0, StatisticsMetrics.completionRate(0, 0));
    }

    @Test
    void shouldUseWeightedCompletionAcrossAllSurveys() {
        var overview = new StatisticsOverview(2, 2, 4, 5, 8);
        assertEquals(2.0, overview.averageResponsesPerSurvey());
        assertEquals(1.25, overview.averageAnsweredQuestions());
        assertEquals(62.5, overview.completionRate());
    }
}
