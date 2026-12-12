package com.surveyhub.dto;

public record OptionStatistics(
        Long optionId,
        String optionText,
        long answerCount,
        double percentage
) {
}