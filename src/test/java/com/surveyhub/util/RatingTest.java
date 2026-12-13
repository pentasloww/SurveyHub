package com.surveyhub.util;

import com.google.gson.Gson;
import com.surveyhub.dto.*;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.QuestionType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RatingTest {

    private final Gson gson = new Gson();

    private QuestionRequest createRequest(String options) {

        String json = """
                {
                    "questionText": "Rate the survey",
                    "questionType": "RATING",
                    "required": true,
                    "options": %s
                }
                """.formatted(options);

        return gson.fromJson(json, QuestionRequest.class);
    }

    private QuestionResponse ratingQuestion(boolean required) {

        return new QuestionResponse(
                1L,
                "Rate the survey",
                QuestionType.RATING,
                required,
                0,
                List.of(
                        new QuestionResponse.OptionResponse(10L, "1", 0),
                        new QuestionResponse.OptionResponse(11L, "2", 1),
                        new QuestionResponse.OptionResponse(12L, "3", 2)
                )
        );
    }

    @Test
    void shouldAcceptValidRatingScale() {

        QuestionRequest request =
                createRequest("[\"1\",\"2\",\"3\",\"4\",\"5\"]");

        assertDoesNotThrow(
                () -> QuestionValidator.validate(request)
        );
    }

    @Test
    void shouldRejectNonNumericRating() {

        QuestionRequest request =
                createRequest("[\"1\",\"hello\",\"3\"]");

        assertThrows(
                ValidationException.class,
                () -> QuestionValidator.validate(request)
        );
    }

    @Test
    void shouldRejectRatingOutsideRange() {

        QuestionRequest request =
                createRequest("[\"19\",\"20\",\"21\"]");

        assertThrows(
                ValidationException.class,
                () -> QuestionValidator.validate(request)
        );
    }

    @Test
    void shouldRejectNonConsecutiveRating() {

        QuestionRequest request =
                createRequest("[\"1\",\"3\",\"5\"]");

        assertThrows(
                ValidationException.class,
                () -> QuestionValidator.validate(request)
        );
    }

    @Test
    void shouldRejectDuplicateRating() {

        QuestionRequest request =
                createRequest("[\"1\",\"2\",\"2\"]");

        assertThrows(
                ValidationException.class,
                () -> QuestionValidator.validate(request)
        );
    }

    @Test
    void shouldAcceptSingleRatingAnswer() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        1L, List.of(12L), null
                ))
        );

        var answers = SubmissionValidator.validate(
                request,
                List.of(ratingQuestion(true))
        );

        assertEquals(1, answers.size());
        assertEquals(12L, answers.getFirst().getOptionId());
    }

    @Test
    void shouldRejectMultipleRatingAnswers() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        1L, List.of(10L, 11L), null
                ))
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request,
                        List.of(ratingQuestion(true))
                )
        );
    }

    @Test
    void shouldRejectEmptyRequiredRating() {

        SubmissionRequest request =
                new SubmissionRequest(List.of());

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request,
                        List.of(ratingQuestion(true))
                )
        );
    }

    @Test
    void shouldCalculateAverageRating() {

        QuestionStatistics statistics = new QuestionStatistics(
                1L,
                "Rate the survey",
                QuestionType.RATING,
                true,
                4,
                0,
                List.of(
                        new OptionStatistics(10L, "1", 1, 25.0),
                        new OptionStatistics(11L, "2", 1, 25.0),
                        new OptionStatistics(12L, "3", 2, 50.0)
                ),
                List.of()
        );

        assertEquals(2.25, statistics.averageRating(), 0.001);
    }

    @Test
    void shouldReturnNullWhenNoRatingsExist() {

        QuestionStatistics statistics = new QuestionStatistics(
                1L,
                "Rate the survey",
                QuestionType.RATING,
                true,
                0,
                0,
                List.of(
                        new OptionStatistics(10L, "1", 0, 0.0),
                        new OptionStatistics(11L, "2", 0, 0.0)
                ),
                List.of()
        );

        assertNull(statistics.averageRating());
    }
}