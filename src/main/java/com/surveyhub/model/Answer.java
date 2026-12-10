package com.surveyhub.model;

public class Answer {

    private Long id;
    private Long responseId;
    private Long questionId;
    private Long optionId;
    private String answerText;

    public Answer() {
    }

    public Answer(Long id, Long responseId, Long questionId,
                  Long optionId, String answerText) {
        this.id = id;
        this.responseId = responseId;
        this.questionId = questionId;
        this.optionId = optionId;
        this.answerText = answerText;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getResponseId() {
        return responseId;
    }

    public void setResponseId(Long responseId) {
        this.responseId = responseId;
    }

    public Long getQuestionId() {
        return questionId;
    }

    public void setQuestionId(Long questionId) {
        this.questionId = questionId;
    }

    public Long getOptionId() {
        return optionId;
    }

    public void setOptionId(Long optionId) {
        this.optionId = optionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public void setAnswerText(String answerText) {
        this.answerText = answerText;
    }
}