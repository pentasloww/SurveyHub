package com.surveyhub.model;

public record QuestionPdf(
        Long questionId,
        String fileName,
        byte[] pdfData
) {
}