package com.surveyhub.model;

public class Question {

    private Long id;
    private Long surveyId;
    private String questionText;
    private QuestionType questionType;
    private boolean required;
    private int position;

    public Question() {
    }

    public Question(Long id, Long surveyId, String questionText,
                    QuestionType questionType, boolean required,
                    int position) {
        this.id = id;
        this.surveyId = surveyId;
        this.questionText = questionText;
        this.questionType = questionType;
        this.required = required;
        this.position = position;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSurveyId() {
        return surveyId;
    }

    public void setSurveyId(Long surveyId) {
        this.surveyId = surveyId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public QuestionType getQuestionType() {
        return questionType;
    }

    public void setQuestionType(QuestionType questionType) {
        this.questionType = questionType;
    }

    public boolean isRequired() {
        return required;
    }

    public void setRequired(boolean required) {
        this.required = required;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }
}