package com.surveyhub.util;

import com.surveyhub.dto.CreateSurveyRequest;
import com.surveyhub.exception.ValidationException;

public final class SurveyValidator {

    private static final int MAX_TITLE_LENGTH = 255;
    private static final int MAX_DESCRIPTION_LENGTH = 2000;

    private SurveyValidator() {
    }

    public static void validateCreation(CreateSurveyRequest request) {

        if (request == null) {
            throw new ValidationException(
                    "Survey data is required");
        }

        validateTitle(request.getTitle());
        validateDescription(request.getDescription());
    }

    public static void validateTitle(String title) {

        if (title == null || title.isBlank()) {
            throw new ValidationException(
                    "Survey title is required");
        }

        if (title.length() > MAX_TITLE_LENGTH) {
            throw new ValidationException(
                    "Survey title must not exceed 255 characters");
        }
    }

    public static void validateDescription(String description) {

        if (description != null
                && description.length() > MAX_DESCRIPTION_LENGTH) {

            throw new ValidationException(
                    "Survey description must not exceed 2000 characters");
        }
    }
}