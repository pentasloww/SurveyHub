package com.surveyhub.util;

import com.surveyhub.dto.AnswerRequest;
import com.surveyhub.dto.QuestionResponse;
import com.surveyhub.dto.SubmissionRequest;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Answer;
import com.surveyhub.model.QuestionType;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SubmissionValidator {

    private SubmissionValidator() {
    }

    public static List<Answer> validate(
            SubmissionRequest request,
            List<QuestionResponse> questions
    ) {

        if (request == null || request.answers() == null) {
            throw new ValidationException(
                    "Submission data is required"
            );
        }

        Map<Long, QuestionResponse> questionMap =
                new HashMap<>();

        for (QuestionResponse question : questions) {
            questionMap.put(question.id(), question);
        }

        Set<Long> answeredQuestions = new HashSet<>();

        List<Answer> result = new ArrayList<>();

        for (AnswerRequest answer : request.answers()) {

            if (answer == null || answer.questionId() == null) {
                throw new ValidationException(
                        "Invalid answer"
                );
            }

            QuestionResponse question =
                    questionMap.get(answer.questionId());

            if (question == null) {
                throw new ValidationException(
                        "Question does not belong to this survey"
                );
            }

            if (!answeredQuestions.add(question.id())) {
                throw new ValidationException(
                        "Duplicate question answer"
                );
            }

            int previousSize = result.size();

            if (question.questionType() == QuestionType.TEXT) {

                validateTextAnswer(
                        question,
                        answer,
                        result
                );

            } else {

                validateChoiceAnswer(
                        question,
                        answer,
                        result
                );
            }

            if (result.size() == previousSize) {
                answeredQuestions.remove(question.id());

                // Пустой необязательный ответ не сохраняется.
                // Повторные записи проверяются отдельно ниже.
                answeredQuestions.add(question.id());
            }
        }

        Set<Long> completedQuestions = new HashSet<>();

        for (Answer answer : result) {
            completedQuestions.add(answer.getQuestionId());
        }

        for (QuestionResponse question : questions) {

            if (question.required()
                    && !completedQuestions.contains(question.id())) {

                throw new ValidationException(
                        "Required question is not answered"
                );
            }
        }

        return result;
    }

    private static void validateTextAnswer(
            QuestionResponse question,
            AnswerRequest request,
            List<Answer> result
    ) {

        if (request.optionIds() != null
                && !request.optionIds().isEmpty()) {

            throw new ValidationException(
                    "Text question cannot contain selected options"
            );
        }

        String text = request.answerText();

        if (text == null || text.isBlank()) {
            return;
        }

        text = text.trim();

        if (text.length() > 5000) {
            throw new ValidationException(
                    "Answer text is too long"
            );
        }

        Answer answer = new Answer();

        answer.setQuestionId(question.id());
        answer.setAnswerText(text);

        result.add(answer);
    }

    private static void validateChoiceAnswer(
            QuestionResponse question,
            AnswerRequest request,
            List<Answer> result
    ) {

        if (request.answerText() != null
                && !request.answerText().isBlank()) {

            throw new ValidationException(
                    "Choice question cannot contain text answer"
            );
        }

        List<Long> selectedOptions = request.optionIds();

        if (selectedOptions == null
                || selectedOptions.isEmpty()) {
            return;
        }

        if ((question.questionType() == QuestionType.SINGLE_CHOICE
                || question.questionType() == QuestionType.RATING)
                && selectedOptions.size() != 1) {

            throw new ValidationException(
                    "Only one option can be selected"
            );
        }

        Set<Long> allowedOptions = new HashSet<>();

        for (QuestionResponse.OptionResponse option
                : question.options()) {

            allowedOptions.add(option.id());
        }

        Set<Long> uniqueOptions = new HashSet<>();

        for (Long optionId : selectedOptions) {

            if (optionId == null
                    || !allowedOptions.contains(optionId)) {

                throw new ValidationException(
                        "Invalid answer option"
                );
            }

            if (!uniqueOptions.add(optionId)) {
                throw new ValidationException(
                        "Duplicate selected option"
                );
            }

            Answer answer = new Answer();

            answer.setQuestionId(question.id());
            answer.setOptionId(optionId);

            result.add(answer);
        }
    }
}