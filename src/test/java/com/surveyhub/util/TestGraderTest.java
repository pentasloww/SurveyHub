package com.surveyhub.util;

import com.surveyhub.dto.QuestionResponse;
import com.surveyhub.dto.QuestionResponse.OptionResponse;
import com.surveyhub.dto.TestResult;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Answer;
import com.surveyhub.model.QuestionType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TestGraderTest {

    private QuestionResponse question(long id, QuestionType type,
                                      int points, boolean firstCorrect,
                                      boolean secondCorrect) {
        return new QuestionResponse(id, "Question " + id, type, true, 0,
                List.of(
                        new OptionResponse(id * 10 + 1, "A", 0, firstCorrect),
                        new OptionResponse(id * 10 + 2, "B", 1, secondCorrect),
                        new OptionResponse(id * 10 + 3, "C", 2, false)
                ), points, "Explanation");
    }

    private Answer answer(long questionId, long optionId) {
        return new Answer(null, null, questionId, optionId, null);
    }

    @Test
    void shouldAwardPointsForCorrectSingleAnswer() {
        var question = question(1, QuestionType.SINGLE_CHOICE, 5, true, false);
        var result = TestGrader.grade(List.of(question), List.of(answer(1, 11)));
        assertEquals(5, result.earnedPoints());
        assertEquals(5, result.maxPoints());
        assertTrue(result.questions().get(0).correct());
    }

    @Test
    void shouldGiveZeroForIncorrectSingleAnswer() {
        var question = question(1, QuestionType.SINGLE_CHOICE, 5, true, false);
        var result = TestGrader.grade(List.of(question), List.of(answer(1, 12)));
        assertEquals(0, result.earnedPoints());
        assertFalse(result.questions().get(0).correct());
    }

    @Test
    void shouldAwardPointsForAllCorrectOptions() {
        var question = question(1, QuestionType.MULTIPLE_CHOICE, 10, true, true);
        var result = TestGrader.grade(List.of(question),
                List.of(answer(1, 12), answer(1, 11)));
        assertEquals(10, result.earnedPoints());
        assertTrue(result.questions().get(0).correct());
    }

    @Test
    void shouldGiveZeroForPartialAnswer() {
        var question = question(1, QuestionType.MULTIPLE_CHOICE, 10, true, true);
        var result = TestGrader.grade(List.of(question), List.of(answer(1, 11)));
        assertEquals(0, result.earnedPoints());
        assertFalse(result.questions().get(0).correct());
    }

    @Test
    void shouldGiveZeroWhenWrongOptionIsAlsoSelected() {
        var question = question(1, QuestionType.MULTIPLE_CHOICE, 10, true, true);
        var result = TestGrader.grade(List.of(question),
                List.of(answer(1, 11), answer(1, 12), answer(1, 13)));
        assertEquals(0, result.earnedPoints());
        assertFalse(result.questions().get(0).correct());
    }

    @Test
    void shouldGiveZeroForUnansweredQuestion() {
        var question = question(1, QuestionType.SINGLE_CHOICE, 5, true, false);
        var result = TestGrader.grade(List.of(question), List.of());
        assertEquals(0, result.earnedPoints());
        assertTrue(result.questions().get(0).selectedOptions().isEmpty());
    }

    @Test
    void shouldCalculateTotalAndReturnAnswerReview() {
        var first = question(1, QuestionType.SINGLE_CHOICE, 5, true, false);
        var second = question(2, QuestionType.MULTIPLE_CHOICE, 10, true, true);
        TestResult result = TestGrader.grade(List.of(first, second),
                List.of(answer(1, 11), answer(2, 22)));

        assertEquals(5, result.earnedPoints());
        assertEquals(15, result.maxPoints());
        assertEquals(2, result.questions().size());
        assertTrue(result.questions().get(0).correct());
        var review = result.questions().get(1);
        assertFalse(review.correct());
        assertEquals(0, review.earnedPoints());
        assertEquals(10, review.maxPoints());
        assertEquals(List.of("B"), review.selectedOptions());
        assertEquals(List.of("A", "B"), review.correctOptions());
        assertEquals("Explanation", review.explanation());
    }

    @Test
    void shouldRejectEmptyTest() {
        assertThrows(ValidationException.class,
                () -> TestGrader.grade(List.of(), List.of()));
    }

    @Test
    void shouldRejectQuestionWithoutCorrectOption() {
        var question = question(1, QuestionType.SINGLE_CHOICE, 5, false, false);
        assertThrows(ValidationException.class,
                () -> TestGrader.grade(List.of(question), List.of()));
    }

    @Test
    void shouldRejectMultipleCorrectOptionsForSingleChoice() {
        var question = question(1, QuestionType.SINGLE_CHOICE, 5, true, true);
        assertThrows(ValidationException.class,
                () -> TestGrader.grade(List.of(question), List.of()));
    }

    @Test
    void shouldRejectPointsOutsideAllowedRange() {
        for (int points : new int[]{0, 101}) {
            var question = question(1, QuestionType.SINGLE_CHOICE, points, true, false);
            assertThrows(ValidationException.class,
                    () -> TestGrader.grade(List.of(question), List.of()));
        }
    }

    @Test
    void shouldRejectUnsupportedQuestionTypes() {
        for (QuestionType type : List.of(QuestionType.TEXT)) {
            var question = question(1, type, 5, true, false);
            assertThrows(ValidationException.class,
                    () -> TestGrader.grade(List.of(question), List.of()));
        }
    }
}
