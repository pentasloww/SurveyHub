package com.surveyhub.util;

import com.surveyhub.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class AudioValidatorTest {
    @Test
    void acceptsMp3Signature() {
        byte[] bytes = {(byte) 0xff, (byte) 0xfb, (byte) 0x90, 0};
        assertDoesNotThrow(() -> AudioValidator.validate("test.mp3", "audio/mpeg", bytes));
    }

    @Test
    void acceptsWavSignature() {
        byte[] bytes = {'R','I','F','F',0,0,0,0,'W','A','V','E'};
        assertDoesNotThrow(() -> AudioValidator.validate("test.wav", "audio/wav", bytes));
    }

    @Test
    void acceptsOggSignature() {
        byte[] bytes = new byte[27];
        System.arraycopy("OggS".getBytes(StandardCharsets.US_ASCII), 0, bytes, 0, 4);
        assertDoesNotThrow(() -> AudioValidator.validate("test.ogg", "audio/ogg", bytes));
    }

    @Test
    void rejectsEmptyAudio() {
        assertThrows(ValidationException.class, () -> AudioValidator.validate("test.mp3", "audio/mpeg", new byte[0]));
    }

    @Test
    void rejectsOversizedAudio() {
        byte[] bytes = new byte[AudioValidator.MAX_AUDIO_SIZE + 1];
        assertThrows(ValidationException.class, () -> AudioValidator.validate("test.mp3", "audio/mpeg", bytes));
    }

    @Test
    void rejectsFakeAudio() {
        assertThrows(ValidationException.class, () -> AudioValidator.validate("test.mp3", "audio/mpeg", "fake audio".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void rejectsUnsupportedFormat() {
        assertThrows(ValidationException.class, () -> AudioValidator.validate("test.txt", "text/plain", new byte[]{1,2,3}));
    }

    @Test
    void rejectsWrongContentType() {
        byte[] bytes = {'R','I','F','F',0,0,0,0,'W','A','V','E'};
        assertThrows(ValidationException.class, () -> AudioValidator.validate("test.mp3", "audio/mpeg", bytes));
    }
}
