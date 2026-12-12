package com.surveyhub.service;

import com.surveyhub.dto.SurveyStatistics;
import com.surveyhub.dto.QuestionStatistics;
import com.surveyhub.dto.OptionStatistics;
import com.surveyhub.exception.SurveyNotFoundException;
import com.surveyhub.model.QuestionType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CsvExportServiceTest {

    private StatisticsService statisticsService;
    private CsvExportService csvExportService;
    private SurveyStatistics statistics;

    @BeforeEach
    void setUp() throws SQLException {

        statisticsService = mock(StatisticsService.class);
        csvExportService = new CsvExportService(statisticsService);

        statistics = mock(SurveyStatistics.class);

        when(statistics.title())
                .thenReturn("Опитування студентів");

        when(statistics.description())
                .thenReturn("Якість освіти");

        when(statistics.questions())
                .thenReturn(List.of());

        when(statisticsService.getStatistics(1L, 10L))
                .thenReturn(statistics);
    }

    @Test
    void shouldIncludeUtf8Bom() throws SQLException {

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.startsWith("\uFEFF"));
    }

    @Test
    void shouldIncludeSurveyTitle() throws SQLException {

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains("Опитування студентів"));
    }

    @Test
    void shouldIncludeSurveyDescription() throws SQLException {

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains("Якість освіти"));
    }

    @Test
    void shouldIncludeStatisticsHeaders() throws SQLException {

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains("\"Запитання\""));
        assertTrue(csv.contains("\"Кількість голосів\""));
        assertTrue(csv.contains("\"Відсоток\""));
    }

    @Test
    void shouldUseCommaDelimiter() throws SQLException {

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains(
                "\"Назва опитування\",\"Опитування студентів\""
        ));
    }

    @Test
    void shouldEscapeDoubleQuotes() throws SQLException {

        when(statistics.title())
                .thenReturn("Survey \"Java\"");

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains("\"Survey \"\"Java\"\"\""));
    }

    @Test
    void shouldEscapeCommaInsideValue() throws SQLException {

        when(statistics.title())
                .thenReturn("Java, Python");

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains("\"Java, Python\""));
    }

    @Test
    void shouldHandleNullDescription() throws SQLException {

        when(statistics.description())
                .thenReturn(null);

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains("\"Опис\",\"\""));
    }

    @Test
    void shouldProtectAgainstFormulaInjection()
            throws SQLException {

        when(statistics.title())
                .thenReturn("=1+1");

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains("\"'=1+1\""));
    }

    @Test
    void shouldExportTextAnswers() throws SQLException {

        QuestionStatistics question =
                mock(QuestionStatistics.class);

        when(question.questionType())
                .thenReturn(QuestionType.TEXT);

        when(question.questionText())
                .thenReturn("Ваша думка");

        when(question.textAnswers())
                .thenReturn(List.of("Все чудово"));

        when(statistics.questions())
                .thenReturn(List.of(question));

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains("Ваша думка"));
        assertTrue(csv.contains("Текстова відповідь"));
        assertTrue(csv.contains("Все чудово"));
    }

    @Test
    void shouldExportChoiceOptions() throws SQLException {

        QuestionStatistics question =
                mock(QuestionStatistics.class);

        OptionStatistics option =
                mock(OptionStatistics.class);

        when(question.questionType())
                .thenReturn(QuestionType.SINGLE_CHOICE);

        when(question.questionText())
                .thenReturn("Улюблена мова програмування");

        when(option.optionText())
                .thenReturn("Java");

        when(question.options())
                .thenReturn(List.of(option));

        when(statistics.questions())
                .thenReturn(List.of(question));

        String csv = csvExportService.exportSurvey(1L, 10L);

        assertTrue(csv.contains("Один варіант"));
        assertTrue(csv.contains("\"Java\""));
    }

    @Test
    void shouldRejectUnavailableSurvey() throws SQLException {

        when(statisticsService.getStatistics(2L, 10L))
                .thenThrow(
                        new SurveyNotFoundException(
                                "Survey not found"
                        )
                );

        assertThrows(
                SurveyNotFoundException.class,
                () -> csvExportService.exportSurvey(2L, 10L)
        );
    }

    @Test
    void shouldPropagateDatabaseException()
            throws SQLException {

        when(statisticsService.getStatistics(1L, 10L))
                .thenThrow(new SQLException("Database error"));

        assertThrows(
                SQLException.class,
                () -> csvExportService.exportSurvey(1L, 10L)
        );
    }
}