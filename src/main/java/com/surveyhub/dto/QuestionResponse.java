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
        List<OptionResponse> options,
        int points,
        String explanation
) {

    public QuestionResponse(Long id, String questionText,
                            QuestionType questionType, boolean required,
                            int position, List<OptionResponse> options) {
        this(id, questionText, questionType, required, position,
                options, 1, null);
    }

    public record OptionResponse(
            Long id,
            String optionText,
            int position,
            Boolean isCorrect
    ) {
        public OptionResponse(Long id, String optionText, int position) {
            this(id, optionText, position, null);
        }
    }

    // Public response: never include the answer key or explanation.
    public static QuestionResponse fromQuestion(
            Question question, List<QuestionOption> options) {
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
                                option.getPosition()))
                        .toList(),
                question.getPoints(),
                null
        );
    }

    // Only use after checking survey ownership.
    public static QuestionResponse fromOwnedQuestion(
            Question question, List<QuestionOption> options) {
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
                                option.getPosition(),
                                option.isCorrect()))
                        .toList(),
                question.getPoints(),
                question.getExplanation()
        );
    }
}
