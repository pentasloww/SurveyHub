package com.surveyhub.model;

public record QuestionVideo(Long questionId, String fileName, String contentType, byte[] videoData) {}
