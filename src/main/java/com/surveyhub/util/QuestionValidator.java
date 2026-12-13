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
        if (request.getQuestionType() == QuestionType.RATING) {
            validateRatingOptions(options);
            return;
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
    private static void validateRatingOptions(List<String> options) {

        int previous = 0;

        for (int i = 0; i < options.size(); i++) {

            int value;

            try {
                value = Integer.parseInt(options.get(i));
            } catch (NumberFormatException e) {
                throw new ValidationException(
                        "Rating options must be integers");
            }

            if (value < 1 || value > 20) {
                throw new ValidationException(
                        "Rating must be between 1 and 20");
            }

            if (!String.valueOf(value).equals(options.get(i))) {
                throw new ValidationException(
                        "Invalid rating format");
            }

            if (i > 0 && value != previous + 1) {
                throw new ValidationException(
                        "Rating values must be consecutive");
            }

            previous = value;
        }
    }
}