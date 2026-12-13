package com.surveyhub.util;

import com.surveyhub.exception.ValidationException;

public final class ImageValidator {

    public static final int MAX_IMAGE_SIZE = 5 * 1024 * 1024;

    private ImageValidator() {
    }

    public static void validate(
            String fileName,
            String contentType,
            byte[] data
    ) {

        if (fileName == null
                || fileName.isBlank()
                || fileName.length() > 255) {
            throw new ValidationException("Invalid file name");
        }

        if (data == null || data.length == 0) {
            throw new ValidationException("Image is empty");
        }

        if (data.length > MAX_IMAGE_SIZE) {
            throw new ValidationException("Image exceeds 5 MB");
        }

        if (contentType == null) {
            throw new ValidationException("Unsupported image format");
        }

        boolean valid = switch (contentType) {
            case "image/jpeg" -> isJpeg(data);
            case "image/png" -> isPng(data);
            case "image/webp" -> isWebp(data);
            default -> false;
        };

        if (!valid) {
            throw new ValidationException(
                    "Invalid or unsupported image format"
            );
        }
    }

    private static boolean isJpeg(byte[] data) {

        return data.length >= 4
                && (data[0] & 0xFF) == 0xFF
                && (data[1] & 0xFF) == 0xD8
                && (data[2] & 0xFF) == 0xFF
                && (data[data.length - 2] & 0xFF) == 0xFF
                && (data[data.length - 1] & 0xFF) == 0xD9;
    }

    private static boolean isPng(byte[] data) {

        return data.length >= 8
                && (data[0] & 0xFF) == 0x89
                && data[1] == 0x50
                && data[2] == 0x4E
                && data[3] == 0x47
                && data[4] == 0x0D
                && data[5] == 0x0A
                && data[6] == 0x1A
                && data[7] == 0x0A;
    }

    private static boolean isWebp(byte[] data) {

        return data.length >= 16
                && data[0] == 'R'
                && data[1] == 'I'
                && data[2] == 'F'
                && data[3] == 'F'
                && data[8] == 'W'
                && data[9] == 'E'
                && data[10] == 'B'
                && data[11] == 'P'
                && data[12] == 'V'
                && data[13] == 'P'
                && data[14] == '8'
                && (data[15] == ' '
                || data[15] == 'L'
                || data[15] == 'X');
    }
}