package com.surveyhub.dto;

public record TestHistoryItem(Long responseId, String title, String shareToken,
                              int earnedPoints, int maxPoints, String submittedAt) {
}
