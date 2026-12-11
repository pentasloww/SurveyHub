package com.surveyhub.dto;

import com.surveyhub.model.QuestionType;
import java.util.List;

public class QuestionRequest {

    private String questionText;
    private QuestionType questionType;
    private boolean required = true;
    private List<String> options;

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
}