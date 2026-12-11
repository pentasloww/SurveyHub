package com.surveyhub.util;

import com.surveyhub.dto.RegisterRequest;
import com.surveyhub.dto.LoginRequest;
import com.surveyhub.exception.ValidationException;

import java.util.regex.Pattern;

public final class AuthValidator {

    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[a-zA-Z0-9_]{3,50}$");

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private AuthValidator() {
    }

    public static void validateRegistration(
            RegisterRequest request
    ) {

        if (request == null) {
            throw new ValidationException(
                    "Registration data is required"
            );
        }

        validateUsername(request.getUsername());
        validateEmail(request.getEmail());
        validatePassword(request.getPassword());
    }

    public static void validateLogin(
            LoginRequest request
    ) {

        if (request == null) {
            throw new ValidationException(
                    "Login data is required"
            );
        }

        validateEmail(request.getEmail());

        String password = request.getPassword();

        if (password == null || password.isBlank()) {
            throw new ValidationException(
                    "Password is required"
            );
        }

        if (password.length() > 128) {
            throw new ValidationException(
                    "Password is too long"
            );
        }
    }

    private static void validateUsername(String username) {

        if (username == null || username.isBlank()) {
            throw new ValidationException(
                    "Username is required"
            );
        }

        if (!USERNAME_PATTERN.matcher(username).matches()) {
            throw new ValidationException(
                    "Username must contain 3-50 letters, digits or underscores"
            );
        }
    }

    private static void validateEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new ValidationException(
                    "Email is required"
            );
        }

        if (email.length() > 255
                || !EMAIL_PATTERN.matcher(email).matches()) {

            throw new ValidationException(
                    "Invalid email address"
            );
        }
    }

    private static void validatePassword(String password) {

        if (password == null || password.isBlank()) {
            throw new ValidationException(
                    "Password is required"
            );
        }

        if (password.length() < 8
                || password.length() > 128) {

            throw new ValidationException(
                    "Password must contain 8-128 characters"
            );
        }
    }
}