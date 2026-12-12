package com.surveyhub.service;

import com.surveyhub.dto.SurveyStatistics;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.repository.StatisticsRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class StatisticsServiceTest {

    private StatisticsRepository statisticsRepository;
    private StatisticsService statisticsService;

    @BeforeEach
    void setUp() {

        statisticsRepository =
                mock(StatisticsRepository.class);

        statisticsService =
                new StatisticsService(statisticsRepository);
    }

    @Test
    void shouldReturnSurveyStatistics() throws SQLException {

        SurveyStatistics expected =
                mock(SurveyStatistics.class);

        when(statisticsRepository.getStatistics(10L, 1L))
                .thenReturn(expected);

        SurveyStatistics actual =
                statisticsService.getStatistics(1L, 10L);

        assertSame(expected, actual);

        verify(statisticsRepository)
                .getStatistics(10L, 1L);
    }

    @Test
    void shouldRejectNullUserId() {

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> statisticsService.getStatistics(null, 10L)
        );

        assertEquals(
                "Invalid user ID",
                exception.getMessage()
        );

        verifyNoInteractions(statisticsRepository);
    }

    @Test
    void shouldRejectZeroUserId() {

        assertThrows(
                ValidationException.class,
                () -> statisticsService.getStatistics(0L, 10L)
        );

        verifyNoInteractions(statisticsRepository);
    }

    @Test
    void shouldRejectNegativeUserId() {

        assertThrows(
                ValidationException.class,
                () -> statisticsService.getStatistics(-1L, 10L)
        );

        verifyNoInteractions(statisticsRepository);
    }

    @Test
    void shouldRejectNullSurveyId() {

        ValidationException exception = assertThrows(
                ValidationException.class,
                () -> statisticsService.getStatistics(1L, null)
        );

        assertEquals(
                "Invalid survey ID",
                exception.getMessage()
        );

        verifyNoInteractions(statisticsRepository);
    }

    @Test
    void shouldRejectZeroSurveyId() {

        assertThrows(
                ValidationException.class,
                () -> statisticsService.getStatistics(1L, 0L)
        );

        verifyNoInteractions(statisticsRepository);
    }

    @Test
    void shouldRejectNegativeSurveyId() {

        assertThrows(
                ValidationException.class,
                () -> statisticsService.getStatistics(1L, -10L)
        );

        verifyNoInteractions(statisticsRepository);
    }

    @Test
    void shouldPropagateSurveyNotFoundException()
            throws SQLException {

        when(statisticsRepository.getStatistics(999L, 1L))
                .thenThrow(
                        new SurveyNotFoundException(
                                "Survey not found"
                        )
                );

        assertThrows(
                SurveyNotFoundException.class,
                () -> statisticsService.getStatistics(1L, 999L)
        );

        verify(statisticsRepository)
                .getStatistics(999L, 1L);
    }

    @Test
    void shouldPropagateAccessDeniedAsNotFound()
            throws SQLException {

        when(statisticsRepository.getStatistics(10L, 2L))
                .thenThrow(
                        new SurveyNotFoundException(
                                "Survey not found"
                        )
                );

        assertThrows(
                SurveyNotFoundException.class,
                () -> statisticsService.getStatistics(2L, 10L)
        );

        verify(statisticsRepository)
                .getStatistics(10L, 2L);
    }

    @Test
    void shouldPropagateDatabaseException()
            throws SQLException {

        when(statisticsRepository.getStatistics(10L, 1L))
                .thenThrow(
                        new SQLException("Database error")
                );

        assertThrows(
                SQLException.class,
                () -> statisticsService.getStatistics(1L, 10L)
        );
    }
}