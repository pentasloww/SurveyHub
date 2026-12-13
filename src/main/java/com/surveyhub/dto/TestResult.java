package com.surveyhub.dto;

import java.util.List;

public record TestResult(Long responseId, String submittedAt,
                         int earnedPoints, int maxPoints,
                         List<QuestionResult> questions) {

    public record QuestionResult(Long questionId, String questionText,
                                 int earnedPoints, int maxPoints, boolean correct,
                                 List<String> selectedOptions,
                                 List<String> correctOptions, String explanation) {
    }

    public TestResult withSubmission(Long id, String time) {
        return new TestResult(id, time, earnedPoints, maxPoints, questions);
    }
}
