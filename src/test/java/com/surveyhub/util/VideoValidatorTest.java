package com.surveyhub.util;

import com.surveyhub.exception.ValidationException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VideoValidatorTest {
    private final byte[] mp4 = {0,0,0,16,'f','t','y','p','i','s','o','m',0,0,0,0};
    private final byte[] webm = {0x1a,0x45,(byte)0xdf,(byte)0xa3,(byte)0x87,0x42,(byte)0x82,(byte)0x84,'w','e','b','m'};

    @Test void acceptsMp4Signature() {
        assertDoesNotThrow(() -> VideoValidator.validate("video.mp4", "video/mp4", mp4));
    }
    @Test void acceptsWebmSignature() {
        assertDoesNotThrow(() -> VideoValidator.validate("video.webm", "video/webm", webm));
    }
    @Test void rejectsEmpty() {
        assertThrows(ValidationException.class, () -> VideoValidator.validate("video.mp4", "video/mp4", new byte[0]));
    }
    @Test void rejectsOversized() {
        assertThrows(ValidationException.class, () -> VideoValidator.validate("video.mp4", "video/mp4", new byte[VideoValidator.MAX_VIDEO_SIZE+1]));
    }
    @Test void rejectsMismatchedType() {
        assertThrows(ValidationException.class, () -> VideoValidator.validate("video.webm", "video/webm", mp4));
    }
    @Test void rejectsUnsupportedType() {
        assertThrows(ValidationException.class, () -> VideoValidator.validate("video.mov", "video/quicktime", mp4));
    }
    @Test void rejectsMalformedMp4Header() {
        byte[] invalid = mp4.clone(); invalid[3] = 100;
        assertThrows(ValidationException.class, () -> VideoValidator.validate("video.mp4", "video/mp4", invalid));
    }
    @Test void rejectsBadFileName() {
        assertThrows(ValidationException.class, () -> VideoValidator.validate("", "video/mp4", mp4));
    }
    @Test void acceptsYoutubeId() {
        assertDoesNotThrow(() -> YouTubeValidator.validate("dQw4w9WgXcQ"));
    }
    @Test void rejectsYoutubeUrlAsId() {
        assertThrows(ValidationException.class, () -> YouTubeValidator.validate("https://example.com/"));
    }
    @Test void rejectsInvalidYoutubeId() {
        assertThrows(ValidationException.class, () -> YouTubeValidator.validate("abcdefghij!"));
    }
    @Test void rejectsNullYoutubeId() {
        assertThrows(ValidationException.class, () -> YouTubeValidator.validate(null));
    }
}
