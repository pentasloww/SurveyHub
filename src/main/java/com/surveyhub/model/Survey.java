package com.surveyhub.model;

import java.time.LocalDateTime;

public class Survey {

    private Long id;
    private Long userId;
    private String title;
    private String description;
    private String shareToken;
    private boolean published;
    private LocalDateTime createdAt;
    private SurveyMode surveyMode = SurveyMode.SURVEY;

    public Survey() {
    }

    public Survey(Long id, Long userId, String title,
                  String description, String shareToken,
                  boolean published, LocalDateTime createdAt) {

        this(id, userId, title, description, shareToken,
                published, createdAt, SurveyMode.SURVEY);
    }

    public Survey(Long id, Long userId, String title,
                  String description, String shareToken,
                  boolean published, LocalDateTime createdAt,
                  SurveyMode surveyMode) {

        this.id = id;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.shareToken = shareToken;
        this.published = published;
        this.createdAt = createdAt;
        this.surveyMode = surveyMode;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getShareToken() {
        return shareToken;
    }

    public void setShareToken(String shareToken) {
        this.shareToken = shareToken;
    }

    public boolean isPublished() {
        return published;
    }

    public void setPublished(boolean published) {
        this.published = published;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public SurveyMode getSurveyMode() {
        return surveyMode;
    }

    public void setSurveyMode(SurveyMode surveyMode) {
        this.surveyMode = surveyMode;
    }
}