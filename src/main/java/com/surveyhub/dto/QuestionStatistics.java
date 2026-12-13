package com.surveyhub.dto;

import com.surveyhub.model.QuestionType;

import java.util.List;

public record QuestionStatistics(
        Long questionId,
        String questionText,
        QuestionType questionType,
        boolean required,
        long answeredCount,
        long skippedCount,
        List<OptionStatistics> options,
        List<String> textAnswers,
        Double averageRating
) {

    public QuestionStatistics(
            Long questionId,
            String questionText,
            QuestionType questionType,
            boolean required,
            long answeredCount,
            long skippedCount,
            List<OptionStatistics> options,
            List<String> textAnswers
    ) {
        this(
                questionId,
                questionText,
                questionType,
                required,
                answeredCount,
                skippedCount,
                options,
                textAnswers,
                calculateAverageRating(questionType, options)
        );
    }

    private static Double calculateAverageRating(
            QuestionType questionType,
            List<OptionStatistics> options
    ) {

        if (questionType != QuestionType.RATING
                || options == null
                || options.isEmpty()) {
            return null;
        }

        double totalScore = 0;
        long totalVotes = 0;

        for (OptionStatistics option : options) {

            int rating = Integer.parseInt(option.optionText());

            totalScore += (double) rating * option.answerCount();
            totalVotes += option.answerCount();
        }

        if (totalVotes == 0) {
            return null;
        }

        return totalScore / totalVotes;
    }
}