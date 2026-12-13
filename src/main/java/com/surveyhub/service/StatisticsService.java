package com.surveyhub.service;

import com.surveyhub.dto.SurveyStatistics;
import com.surveyhub.dto.StatisticsOverview;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.repository.StatisticsRepository;

import java.sql.SQLException;

public class StatisticsService {

    private final StatisticsRepository statisticsRepository;

    public StatisticsService() {
        this(new StatisticsRepository());
    }

    public StatisticsService(
            StatisticsRepository statisticsRepository
    ) {
        this.statisticsRepository = statisticsRepository;
    }

    public StatisticsOverview getOverview(Long userId) throws SQLException {
        if (userId == null || userId <= 0) {
            throw new ValidationException("Invalid user ID");
        }
        return statisticsRepository.getOverview(userId);
    }

    public SurveyStatistics getStatistics(
            Long userId,
            Long surveyId
    ) throws SQLException {

        if (userId == null || userId <= 0) {

            throw new ValidationException(
                    "Invalid user ID"
            );
        }

        if (surveyId == null || surveyId <= 0) {

            throw new ValidationException(
                    "Invalid survey ID"
            );
        }

        return statisticsRepository.getStatistics(
                surveyId,
                userId
        );
    }
}