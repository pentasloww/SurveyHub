package com.surveyhub.dto;

import java.util.List;

public record AnswerRequest(
        Long questionId,
        List<Long> optionIds,
        String answerText
) {
}