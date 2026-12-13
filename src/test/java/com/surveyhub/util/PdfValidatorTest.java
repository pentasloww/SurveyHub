package com.surveyhub.util;

import com.surveyhub.exception.ValidationException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class PdfValidatorTest {

    private final byte[] pdfData =
            "%PDF-1.7\n%%EOF"
                    .getBytes(StandardCharsets.UTF_8);

    @Test
    void shouldAcceptPdfSignature() {

        assertDoesNotThrow(() ->
                PdfValidator.validate(
                        "document.pdf",
                        "application/pdf",
                        pdfData
                )
        );
    }

    @Test
    void shouldAcceptUppercaseExtension() {

        assertDoesNotThrow(() ->
                PdfValidator.validate(
                        "document.PDF",
                        "application/pdf",
                        pdfData
                )
        );
    }

    @Test
    void shouldRejectEmptyFile() {

        assertThrows(ValidationException.class, () ->
                PdfValidator.validate(
                        "document.pdf",
                        "application/pdf",
                        new byte[0]
                )
        );
    }

    @Test
    void shouldRejectNullFile() {

        assertThrows(ValidationException.class, () ->
                PdfValidator.validate(
                        "document.pdf",
                        "application/pdf",
                        null
                )
        );
    }

    @Test
    void shouldRejectLargeFile() {

        byte[] data = new byte[
                PdfValidator.MAX_PDF_SIZE + 1
                ];

        assertThrows(ValidationException.class, () ->
                PdfValidator.validate(
                        "document.pdf",
                        "application/pdf",
                        data
                )
        );
    }

    @Test
    void shouldRejectInvalidExtension() {

        assertThrows(ValidationException.class, () ->
                PdfValidator.validate(
                        "document.txt",
                        "application/pdf",
                        pdfData
                )
        );
    }

    @Test
    void shouldRejectInvalidContentType() {

        assertThrows(ValidationException.class, () ->
                PdfValidator.validate(
                        "document.pdf",
                        "text/plain",
                        pdfData
                )
        );
    }

    @Test
    void shouldRejectFakePdf() {

        assertThrows(ValidationException.class, () ->
                PdfValidator.validate(
                        "document.pdf",
                        "application/pdf",
                        "Fake document".getBytes(
                                StandardCharsets.UTF_8
                        )
                )
        );
    }

    @Test
    void shouldRejectEmptyFileName() {

        assertThrows(ValidationException.class, () ->
                PdfValidator.validate(
                        "",
                        "application/pdf",
                        pdfData
                )
        );
    }

    @Test
    void shouldRejectInvalidFileName() {

        assertThrows(ValidationException.class, () ->
                PdfValidator.validate(
                        "document\n.pdf",
                        "application/pdf",
                        pdfData
                )
        );
    }
}