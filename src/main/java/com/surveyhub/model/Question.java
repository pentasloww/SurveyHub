package com.surveyhub.model;

public class Question {

    private Long id;
    private Long surveyId;
    private String questionText;
    private QuestionType questionType;
    private boolean required;
    private int position;
    private int points = 1;
    private String explanation;

    public Question() {
    }

    public Question(Long id, Long surveyId, String questionText,
                    QuestionType questionType, boolean required,
                    int position) {

        this(id, surveyId, questionText, questionType,
                required, position, 1, null);
    }

    public Question(Long id, Long surveyId, String questionText,
                    QuestionType questionType, boolean required,
                    int position, int points, String explanation) {

        this.id = id;
        this.surveyId = surveyId;
        this.questionText = questionText;
        this.questionType = questionType;
        this.required = required;
        this.position = position;
        this.points = points;
        this.explanation = explanation;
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

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }
}