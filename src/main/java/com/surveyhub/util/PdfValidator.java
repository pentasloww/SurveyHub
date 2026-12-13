package com.surveyhub.util;

import com.surveyhub.exception.ValidationException;

import java.util.Locale;

public final class PdfValidator {

    public static final int MAX_PDF_SIZE =
            10 * 1024 * 1024;

    private PdfValidator() {
    }

    public static void validate(
            String fileName,
            String contentType,
            byte[] data
    ) {

        if (fileName == null
                || fileName.isBlank()
                || fileName.length() > 255
                || fileName.chars().anyMatch(Character::isISOControl)) {

            throw new ValidationException(
                    "Invalid file name"
            );
        }

        if (!fileName.toLowerCase(Locale.ROOT)
                .endsWith(".pdf")) {

            throw new ValidationException(
                    "Only PDF files are allowed"
            );
        }

        if (!"application/pdf".equals(contentType)) {

            throw new ValidationException(
                    "Unsupported PDF format"
            );
        }

        if (data == null || data.length == 0) {

            throw new ValidationException(
                    "PDF file is empty"
            );
        }

        if (data.length > MAX_PDF_SIZE) {

            throw new ValidationException(
                    "PDF exceeds 10 MB"
            );
        }

        if (!isPdf(data)) {

            throw new ValidationException(
                    "Invalid PDF file"
            );
        }
    }

    private static boolean isPdf(byte[] data) {

        return data.length >= 8
                && data[0] == '%'
                && data[1] == 'P'
                && data[2] == 'D'
                && data[3] == 'F'
                && data[4] == '-';
    }
}