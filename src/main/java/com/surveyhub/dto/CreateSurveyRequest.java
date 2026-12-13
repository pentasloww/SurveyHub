package com.surveyhub.dto;

import com.surveyhub.model.SurveyMode;

public class CreateSurveyRequest {

    private String title;
    private String description;
    private SurveyMode surveyMode = SurveyMode.SURVEY;

    public CreateSurveyRequest() {
    }

    public CreateSurveyRequest(String title, String description) {
        this(title, description, SurveyMode.SURVEY);
    }

    public CreateSurveyRequest(String title, String description,
                               SurveyMode surveyMode) {
        this.title = title;
        this.description = description;
        this.surveyMode = surveyMode;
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
    public SurveyMode getSurveyMode() {
        return surveyMode;
    }

    public void setSurveyMode(SurveyMode surveyMode) {
        this.surveyMode = surveyMode;
    }
}
