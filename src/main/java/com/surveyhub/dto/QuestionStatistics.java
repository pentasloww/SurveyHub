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
        List<String> textAnswers
) {
}