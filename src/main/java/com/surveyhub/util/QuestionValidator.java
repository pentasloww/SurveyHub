package com.surveyhub.util;

import com.surveyhub.dto.QuestionRequest;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionType;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class QuestionValidator {

    private QuestionValidator() {
    }

    public static void validate(QuestionRequest request) {

        if (request == null) {
            throw new ValidationException(
                    "Question data is required");
        }

        String text = request.getQuestionText();

        if (text == null || text.isBlank()) {
            throw new ValidationException(
                    "Question text is required");
        }

        if (text.trim().length() > 1000) {
            throw new ValidationException(
                    "Question text is too long");
        }

        if (request.getQuestionType() == null) {
            throw new ValidationException(
                    "Invalid question type");
        }

        List<String> options = request.getOptions();

        if (request.getQuestionType() == QuestionType.TEXT) {

            if (options != null && !options.isEmpty()) {
                throw new ValidationException(
                        "Text questions cannot have options");
            }

            return;
        }

        if (options == null || options.size() < 2) {
            throw new ValidationException(
                    "At least two options are required");
        }

        if (options.size() > 20) {
            throw new ValidationException(
                    "Maximum 20 options are allowed");
        }

        Set<String> uniqueOptions = new HashSet<>();

        for (String option : options) {

            if (option == null || option.isBlank()) {
                throw new ValidationException(
                        "Option text is required");
            }

            if (option.trim().length() > 500) {
                throw new ValidationException(
                        "Option text is too long");
            }

            String normalized = option.trim()
                    .toLowerCase(Locale.ROOT);

            if (!uniqueOptions.add(normalized)) {
                throw new ValidationException(
                        "Duplicate options are not allowed");
            }
        }
    }
}