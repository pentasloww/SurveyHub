package com.surveyhub.util;

import com.surveyhub.exception.ValidationException;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class ImageValidatorTest {

    private byte[] createImage(String format)
            throws IOException {

        BufferedImage image = new BufferedImage(
                10, 10, BufferedImage.TYPE_INT_RGB
        );

        ByteArrayOutputStream output =
                new ByteArrayOutputStream();

        ImageIO.write(image, format, output);

        return output.toByteArray();
    }

    @Test
    void shouldAcceptValidPng() throws IOException {

        byte[] data = createImage("png");

        assertDoesNotThrow(() ->
                ImageValidator.validate(
                        "photo.png", "image/png", data
                )
        );
    }

    @Test
    void shouldAcceptValidJpeg() throws IOException {

        byte[] data = createImage("jpeg");

        assertDoesNotThrow(() ->
                ImageValidator.validate(
                        "photo.jpg", "image/jpeg", data
                )
        );
    }

    @Test
    void shouldAcceptWebpSignature() {

        byte[] data = {
                'R', 'I', 'F', 'F',
                8, 0, 0, 0,
                'W', 'E', 'B', 'P',
                'V', 'P', '8', ' '
        };

        assertDoesNotThrow(() ->
                ImageValidator.validate(
                        "photo.webp", "image/webp", data
                )
        );
    }

    @Test
    void shouldRejectEmptyImage() {

        assertThrows(ValidationException.class, () ->
                ImageValidator.validate(
                        "photo.png", "image/png", new byte[0]
                )
        );
    }

    @Test
    void shouldRejectNullImage() {

        assertThrows(ValidationException.class, () ->
                ImageValidator.validate(
                        "photo.png", "image/png", null
                )
        );
    }

    @Test
    void shouldRejectLargeImage() {

        byte[] data = new byte[
                ImageValidator.MAX_IMAGE_SIZE + 1
                ];

        assertThrows(ValidationException.class, () ->
                ImageValidator.validate(
                        "photo.png", "image/png", data
                )
        );
    }

    @Test
    void shouldRejectUnsupportedFormat() {

        assertThrows(ValidationException.class, () ->
                ImageValidator.validate(
                        "file.pdf",
                        "application/pdf",
                        new byte[]{1, 2, 3}
                )
        );
    }

    @Test
    void shouldRejectFakeImage() {

        assertThrows(ValidationException.class, () ->
                ImageValidator.validate(
                        "fake.png",
                        "image/png",
                        "Not an image".getBytes()
                )
        );
    }

    @Test
    void shouldRejectEmptyFileName() throws IOException {

        byte[] data = createImage("png");

        assertThrows(ValidationException.class, () ->
                ImageValidator.validate(
                        "", "image/png", data
                )
        );
    }

    @Test
    void shouldRejectIncorrectContentType()
            throws IOException {

        byte[] data = createImage("png");

        assertThrows(ValidationException.class, () ->
                ImageValidator.validate(
                        "photo.jpg", "image/jpeg", data
                )
        );
    }
}