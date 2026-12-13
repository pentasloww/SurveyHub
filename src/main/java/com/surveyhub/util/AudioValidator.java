package com.surveyhub.util;

import com.surveyhub.exception.ValidationException;

public final class AudioValidator {
    public static final int MAX_AUDIO_SIZE = 10 * 1024 * 1024;

    private AudioValidator() {}

    public static void validate(String fileName, String contentType, byte[] data) {
        if (fileName == null || fileName.isBlank() || fileName.length() > 255
                || fileName.chars().anyMatch(Character::isISOControl)) {
            throw new ValidationException("Invalid file name");
        }
        if (data == null || data.length == 0) throw new ValidationException("Audio is empty");
        if (data.length > MAX_AUDIO_SIZE) throw new ValidationException("Audio exceeds 10 MB");
        if (contentType == null) throw new ValidationException("Unsupported audio format");
        boolean valid = switch (contentType) {
            case "audio/mpeg" -> data.length >= 4 && (matches(data, 0, "ID3") && data.length >= 10
                    || (data[0] & 255) == 255 && (data[1] & 224) == 224
                    && (data[1] & 24) != 8 && (data[1] & 6) != 0
                    && (data[2] & 240) != 240 && (data[2] & 12) != 12);
            case "audio/wav" -> data.length >= 12 && matches(data, 0, "RIFF") && matches(data, 8, "WAVE");
            case "audio/ogg" -> data.length >= 27 && matches(data, 0, "OggS") && data[4] == 0;
            default -> false;
        };
        if (!valid) throw new ValidationException("Invalid or unsupported audio format");
    }

    private static boolean matches(byte[] data, int offset, String signature) {
        if (data.length < offset + signature.length()) return false;
        for (int i = 0; i < signature.length(); i++) {
            if (data[offset + i] != signature.charAt(i)) return false;
        }
        return true;
    }
}
