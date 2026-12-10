package com.surveyhub.model;

public class QuestionOption {

    private Long id;
    private Long questionId;
    private String optionText;
    private int position;

    public QuestionOption() {
    }

    public QuestionOption(Long id, Long questionId,
                          String optionText, int position) {
        this.id = id;
        this.questionId = questionId;
        this.optionText = optionText;
        this.position = position;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public String getOptionText() {
        return optionText;
    }

    public void setOptionText(String optionText) {
        this.optionText = optionText;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }
}