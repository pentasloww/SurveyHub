package com.surveyhub.model;

public class QuestionOption {

    private Long id;
    private Long questionId;
    private String optionText;
    private int position;
    private boolean isCorrect;

    public QuestionOption() {
    }

    public QuestionOption(Long id, Long questionId,
                          String optionText, int position) {

        this(id, questionId, optionText, position, false);
    }

    public QuestionOption(Long id, Long questionId,
                          String optionText, int position,
                          boolean isCorrect) {

        this.id = id;
        this.questionId = questionId;
        this.optionText = optionText;
        this.position = position;
        this.isCorrect = isCorrect;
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

    public boolean isCorrect() {
        return isCorrect;
    }

    public void setCorrect(boolean correct) {
        this.isCorrect = correct;
    }
}