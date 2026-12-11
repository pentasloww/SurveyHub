package com.surveyhub.dto;

import java.util.List;

public record SubmissionRequest(
        List<AnswerRequest> answers
) {
}