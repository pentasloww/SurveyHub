package com.surveyhub.dto;

import com.surveyhub.model.QuestionType;
import java.util.List;

public class QuestionRequest {

    private String questionText;
    private QuestionType questionType;
    private boolean required = true;
    private List<String> options;
    private int points = 1;
    private String explanation;
    private List<Integer> correctOptionIndexes;

    public String getQuestionText() {
        return questionText;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public boolean isRequired() {
        return required;
    }

    public List<String> getOptions() {
        return options;
    }
    public int getPoints() {
        return points;
    }

    public String getExplanation() {
        return explanation;
    }

    public List<Integer> getCorrectOptionIndexes() {
        return correctOptionIndexes == null ? List.of() : correctOptionIndexes;
    }
}
