package com.surveyhub.model;

import java.time.LocalDateTime;

public class Response {

    private Long id;
    private Long surveyId;
    private LocalDateTime submittedAt;

    public Response() {
    }

    public Response(Long id, Long surveyId,
                    LocalDateTime submittedAt) {
        this.id = id;
        this.surveyId = surveyId;
        this.submittedAt = submittedAt;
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

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}