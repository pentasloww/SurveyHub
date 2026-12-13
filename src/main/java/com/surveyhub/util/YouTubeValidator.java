package com.surveyhub.util;

import com.surveyhub.exception.ValidationException;

public final class YouTubeValidator {
    private YouTubeValidator() {}

    public static void validate(String videoId) {
        if (videoId == null || !videoId.matches("[A-Za-z0-9_-]{11}")) {
            throw new ValidationException("Invalid YouTube video ID");
        }
    }
}
