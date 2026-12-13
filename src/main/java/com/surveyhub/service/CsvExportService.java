package com.surveyhub.service;

import com.surveyhub.dto.OptionStatistics;
import com.surveyhub.dto.QuestionStatistics;
import com.surveyhub.dto.SurveyStatistics;

import java.sql.SQLException;

public class CsvExportService {

    private final StatisticsService statisticsService;

    public CsvExportService() {
        this(new StatisticsService());
    }

    public CsvExportService(
            StatisticsService statisticsService
    ) {
        this.statisticsService = statisticsService;
    }

    public String exportSurvey(
            Long userId,
            Long surveyId
    ) throws SQLException {

        SurveyStatistics statistics =
                statisticsService.getStatistics(
                        userId,
                        surveyId
                );

        StringBuilder csv = new StringBuilder();

        csv.append('\uFEFF');

        appendRow(
                csv,
                "Назва опитування",
                statistics.title()
        );

        appendRow(
                csv,
                "Опис",
                statistics.description()
        );

        appendRow(
                csv,
                "Усього респондентів",
                String.valueOf(statistics.totalResponses())
        );

        appendRow(
                csv,
                "Кількість запитань",
                String.valueOf(statistics.totalQuestions())
        );

        csv.append("\r\n");

        appendRow(
                csv,
                "Запитання",
                "Тип запитання",
                "Варіант або текст відповіді",
                "Кількість голосів",
                "Відсоток",
                "Відповіли",
                "Пропустили",
                "Середня оцінка"
        );

        for (QuestionStatistics question :
                statistics.questions()) {

            if ("TEXT".equals(
                    question.questionType().name()
            )) {

                if (question.textAnswers().isEmpty()) {

                    appendRow(
                            csv,
                            question.questionText(),
                            translateType(
                                    question.questionType().name()
                            ),
                            "",
                            "0",
                            "",
                            String.valueOf(question.answeredCount()),
                            String.valueOf(question.skippedCount()),
                            question.averageRating() == null
                                    ? ""
                                    : String.format(java.util.Locale.ROOT,
                                    "%.2f", question.averageRating())
                    );
                }

                for (String answer :
                        question.textAnswers()) {

                    appendRow(
                            csv,
                            question.questionText(),
                            translateType(
                                    question.questionType().name()
                            ),
                            answer,
                            "",
                            "",
                            String.valueOf(question.answeredCount()),
                            String.valueOf(question.skippedCount()),
                            question.averageRating() == null
                                    ? ""
                                    : String.format(java.util.Locale.ROOT,
                                    "%.2f", question.averageRating())
                    );
                }

            } else {

                for (OptionStatistics option :
                        question.options()) {

                    appendRow(
                            csv,
                            question.questionText(),
                            translateType(
                                    question.questionType().name()
                            ),
                            option.optionText(),
                            String.valueOf(option.answerCount()),
                            String.valueOf(option.percentage()) + "%",
                            String.valueOf(question.answeredCount()),
                            String.valueOf(question.skippedCount()),
                            question.averageRating() == null
                                    ? ""
                                    : String.format(java.util.Locale.ROOT,
                                    "%.2f", question.averageRating())
                    );
                }
            }
        }

        return csv.toString();
    }

    private void appendRow(
            StringBuilder csv,
            String... values
    ) {

        for (int i = 0; i < values.length; i++) {

            if (i > 0) {
                csv.append(',');
            }

            csv.append(escape(values[i]));
        }

        csv.append("\r\n");
    }

    private String escape(String value) {

        if (value == null) {
            return "\"\"";
        }

        String trimmed = value.stripLeading();

        if (trimmed.startsWith("=")
                || trimmed.startsWith("+")
                || trimmed.startsWith("-")
                || trimmed.startsWith("@")
                || value.startsWith("\t")
                || value.startsWith("\r")
                || value.startsWith("\n")) {

            value = "'" + value;
        }

        return "\"" +
                value.replace("\"", "\"\"")
                + "\"";
    }

    private String translateType(String type) {

        return switch (type) {

            case "SINGLE_CHOICE" -> "Один варіант";

            case "MULTIPLE_CHOICE" -> "Декілька варіантів";

            case "TEXT" -> "Текстова відповідь";
            case "RATING" -> "Числова шкала";

            default -> type;
        };
    }
}