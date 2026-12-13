package com.surveyhub.dto;

import com.surveyhub.model.Survey;
import com.surveyhub.model.SurveyMode;

public class SurveyResponse {

    private final Long id;
    private final String title;
    private final String description;
    private final String shareToken;
    private final boolean published;
    private final String createdAt;
    private final long responseCount;
    private final SurveyMode surveyMode;

    public SurveyResponse(Long id,
                          String title,
                          String description,
                          String shareToken,
                          boolean published,
                          String createdAt,
                          long responseCount) {
        this(id, title, description, shareToken, published,
                createdAt, responseCount, SurveyMode.SURVEY);
    }

    public SurveyResponse(Long id, String title, String description,
                          String shareToken, boolean published,
                          String createdAt, long responseCount,
                          SurveyMode surveyMode) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.shareToken = shareToken;
        this.published = published;
        this.createdAt = createdAt;
        this.responseCount = responseCount;
        this.surveyMode = surveyMode;
    }

    public static SurveyResponse fromSurvey(
            Survey survey, long responseCount) {

        return new SurveyResponse(
                survey.getId(),
                survey.getTitle(),
                survey.getDescription(),
                survey.getShareToken(),
                survey.isPublished(),
                survey.getCreatedAt() == null
                        ? null
                        : survey.getCreatedAt().toString(),
                responseCount,
                survey.getSurveyMode()
        );
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getShareToken() {
        return shareToken;
    }

    public boolean isPublished() {
        return published;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public long getResponseCount() {
        return responseCount;
    }
    public SurveyMode getSurveyMode() {
        return surveyMode;
    }
}
