package com.surveyhub.util;

import com.surveyhub.exception.ValidationException;

public final class VideoValidator {
    public static final int MAX_VIDEO_SIZE = 25 * 1024 * 1024;

    private VideoValidator() {}

    public static void validate(String fileName, String contentType, byte[] data) {
        if (fileName == null || fileName.isBlank() || fileName.length() > 255
                || fileName.chars().anyMatch(Character::isISOControl)) {
            throw new ValidationException("Invalid file name");
        }
        if (data == null || data.length == 0) {
            throw new ValidationException("Video is empty");
        }
        if (data.length > MAX_VIDEO_SIZE) {
            throw new ValidationException("Video exceeds 25 MB");
        }
        if (contentType == null) throw new ValidationException("Unsupported video format");
        boolean valid = switch (contentType) {
            case "video/mp4" -> isMp4(data);
            case "video/webm" -> isWebm(data);
            default -> false;
        };
        if (!valid) throw new ValidationException("Invalid or unsupported video format");
    }

    private static boolean isMp4(byte[] data) {
        if (data.length < 16 || data[4] != 'f' || data[5] != 't'
                || data[6] != 'y' || data[7] != 'p') return false;
        long size = ((long)(data[0] & 255) << 24) | ((long)(data[1] & 255) << 16)
                | ((long)(data[2] & 255) << 8) | (data[3] & 255);
        return size >= 16 && size <= data.length;
    }

    private static boolean isWebm(byte[] data) {
        if (data.length < 12 || (data[0] & 255) != 0x1a || (data[1] & 255) != 0x45
                || (data[2] & 255) != 0xdf || (data[3] & 255) != 0xa3) return false;
        // Look for the EBML DocType element (0x4282, length 4, "webm") in the header.
        for (int i = 4; i + 6 < Math.min(data.length, 4096); i++) {
            if (data[i] == 0x42 && (data[i+1] & 255) == 0x82
                    && (data[i+2] & 255) == 0x84 && data[i+3] == 'w'
                    && data[i+4] == 'e' && data[i+5] == 'b' && data[i+6] == 'm') return true;
        }
        return false;
    }
}
