package com.surveyhub.model;

public record QuestionImage(
        Long questionId,
        String fileName,
        String contentType,
        byte[] imageData
) {
}