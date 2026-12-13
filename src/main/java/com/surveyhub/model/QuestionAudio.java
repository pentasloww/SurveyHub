package com.surveyhub.model;

public record QuestionAudio(Long questionId, String fileName, String contentType, byte[] audioData) {}
