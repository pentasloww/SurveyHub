package com.surveyhub.dto;

import com.surveyhub.model.Question;
import com.surveyhub.model.QuestionOption;
import com.surveyhub.model.QuestionType;

import java.util.List;

public record QuestionResponse(
        Long id,
        String questionText,
        QuestionType questionType,
        boolean required,
        int position,
        List<OptionResponse> options
) {

    public record OptionResponse(
            Long id,
            String optionText,
            int position
    ) {}

    public static QuestionResponse fromQuestion(
            Question question,
            List<QuestionOption> options) {

        return new QuestionResponse(
                question.getId(),
                question.getQuestionText(),
                question.getQuestionType(),
                question.isRequired(),
                question.getPosition(),
                options.stream()
                        .map(option -> new OptionResponse(
                                option.getId(),
                                option.getOptionText(),
                                option.getPosition()
                        ))
                        .toList()
        );
    }
}