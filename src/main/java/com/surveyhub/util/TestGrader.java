package com.surveyhub.util;

import com.surveyhub.dto.QuestionResponse;
import com.surveyhub.dto.TestResult;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Answer;
import com.surveyhub.model.QuestionType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TestGrader {

    private TestGrader() {}

    public static TestResult grade(List<QuestionResponse> questions, List<Answer> answers) {
        if (questions.isEmpty()) throw new ValidationException("Test has no questions");
        Map<Long, Set<Long>> selectedByQuestion = new HashMap<>();
        for (Answer answer : answers) {
            selectedByQuestion.computeIfAbsent(answer.getQuestionId(), id -> new HashSet<>())
                    .add(answer.getOptionId());
        }
        int earned = 0;
        int maximum = 0;
        List<TestResult.QuestionResult> details = new ArrayList<>();
        for (QuestionResponse question : questions) {
            Set<Long> correctIds = new HashSet<>();
            List<String> correctOptions = new ArrayList<>();
            List<String> selectedOptions = new ArrayList<>();
            Set<Long> selected = selectedByQuestion.getOrDefault(question.id(), Set.of());
            for (QuestionResponse.OptionResponse option : question.options()) {
                if (Boolean.TRUE.equals(option.isCorrect())) {
                    correctIds.add(option.id());
                    correctOptions.add(option.optionText());
                }
                if (selected.contains(option.id())) selectedOptions.add(option.optionText());
            }
            if (question.points() < 1 || question.points() > 100 || correctIds.isEmpty()
                    || (question.questionType() != QuestionType.SINGLE_CHOICE
                    && question.questionType() != QuestionType.MULTIPLE_CHOICE)
                    || (question.questionType() == QuestionType.SINGLE_CHOICE && correctIds.size() != 1)) {
                throw new ValidationException("Invalid test question settings");
            }
            boolean correct = selected.equals(correctIds);
            int points = correct ? question.points() : 0;
            maximum += question.points();
            earned += points;
            details.add(new TestResult.QuestionResult(question.id(), question.questionText(),
                    points, question.points(), correct, selectedOptions, correctOptions,
                    question.explanation()));
        }
        return new TestResult(null, null, earned, maximum, details);
    }
}
