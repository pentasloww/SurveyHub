package com.surveyhub.util;

import com.surveyhub.dto.AnswerRequest;
import com.surveyhub.dto.QuestionResponse;
import com.surveyhub.dto.SubmissionRequest;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.Answer;
import com.surveyhub.model.QuestionType;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SubmissionValidatorTest {

    private QuestionResponse singleQuestion() {
        return new QuestionResponse(
                1L,
                "Choose one option",
                QuestionType.SINGLE_CHOICE,
                true,
                0,
                List.of(
                        new QuestionResponse.OptionResponse(
                                10L, "Yes", 0
                        ),
                        new QuestionResponse.OptionResponse(
                                11L, "No", 1
                        )
                )
        );
    }

    private QuestionResponse multipleQuestion() {
        return new QuestionResponse(
                2L,
                "Choose multiple options",
                QuestionType.MULTIPLE_CHOICE,
                true,
                1,
                List.of(
                        new QuestionResponse.OptionResponse(
                                20L, "Java", 0
                        ),
                        new QuestionResponse.OptionResponse(
                                21L, "Python", 1
                        )
                )
        );
    }

    private QuestionResponse textQuestion(boolean required) {
        return new QuestionResponse(
                3L,
                "Your opinion",
                QuestionType.TEXT,
                required,
                2,
                List.of()
        );
    }

    @Test
    void shouldAcceptSingleChoiceAnswer() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        1L, List.of(10L), null
                ))
        );

        List<Answer> answers = SubmissionValidator.validate(
                request, List.of(singleQuestion())
        );

        assertEquals(1, answers.size());
        assertEquals(1L, answers.get(0).getQuestionId());
        assertEquals(10L, answers.get(0).getOptionId());
    }

    @Test
    void shouldAcceptMultipleChoiceAnswer() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        2L, List.of(20L, 21L), null
                ))
        );

        List<Answer> answers = SubmissionValidator.validate(
                request, List.of(multipleQuestion())
        );

        assertEquals(2, answers.size());
        assertEquals(20L, answers.get(0).getOptionId());
        assertEquals(21L, answers.get(1).getOptionId());
    }

    @Test
    void shouldAcceptTextAnswer() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        3L, List.of(), "Great survey"
                ))
        );

        List<Answer> answers = SubmissionValidator.validate(
                request, List.of(textQuestion(true))
        );

        assertEquals(1, answers.size());
        assertEquals(
                "Great survey",
                answers.get(0).getAnswerText()
        );
    }

    @Test
    void shouldTrimTextAnswer() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        3L, List.of(), "  Java  "
                ))
        );

        List<Answer> answers = SubmissionValidator.validate(
                request, List.of(textQuestion(true))
        );

        assertEquals("Java", answers.get(0).getAnswerText());
    }

    @Test
    void shouldRejectMissingRequiredAnswer() {

        SubmissionRequest request =
                new SubmissionRequest(List.of());

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request, List.of(singleQuestion())
                )
        );
    }

    @Test
    void shouldAllowSkippedOptionalQuestion() {

        SubmissionRequest request =
                new SubmissionRequest(List.of());

        List<Answer> answers = SubmissionValidator.validate(
                request, List.of(textQuestion(false))
        );

        assertTrue(answers.isEmpty());
    }

    @Test
    void shouldRejectMultipleOptionsForSingleChoice() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        1L, List.of(10L, 11L), null
                ))
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request, List.of(singleQuestion())
                )
        );
    }

    @Test
    void shouldRejectUnknownQuestion() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        999L, List.of(10L), null
                ))
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request, List.of(singleQuestion())
                )
        );
    }

    @Test
    void shouldRejectOptionFromAnotherQuestion() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        1L, List.of(20L), null
                ))
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request,
                        List.of(singleQuestion(), multipleQuestion())
                )
        );
    }

    @Test
    void shouldRejectDuplicateQuestionAnswers() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(
                        new AnswerRequest(
                                1L, List.of(10L), null
                        ),
                        new AnswerRequest(
                                1L, List.of(11L), null
                        )
                )
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request, List.of(singleQuestion())
                )
        );
    }

    @Test
    void shouldRejectDuplicateSelectedOptions() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        2L, List.of(20L, 20L), null
                ))
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request, List.of(multipleQuestion())
                )
        );
    }

    @Test
    void shouldRejectBlankRequiredTextAnswer() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        3L, List.of(), "   "
                ))
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request, List.of(textQuestion(true))
                )
        );
    }

    @Test
    void shouldRejectTooLongTextAnswer() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        3L, List.of(), "a".repeat(5001)
                ))
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request, List.of(textQuestion(true))
                )
        );
    }

    @Test
    void shouldRejectOptionsForTextQuestion() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        3L, List.of(10L), "Answer"
                ))
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request, List.of(textQuestion(true))
                )
        );
    }

    @Test
    void shouldRejectTextForChoiceQuestion() {

        SubmissionRequest request = new SubmissionRequest(
                List.of(new AnswerRequest(
                        1L, List.of(10L), "Invalid text"
                ))
        );

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        request, List.of(singleQuestion())
                )
        );
    }

    @Test
    void shouldRejectNullSubmission() {

        assertThrows(
                ValidationException.class,
                () -> SubmissionValidator.validate(
                        null, List.of(singleQuestion())
                )
        );
    }
}