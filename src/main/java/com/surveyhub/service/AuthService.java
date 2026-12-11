package com.surveyhub.service;

import com.surveyhub.dto.RegisterRequest;
import com.surveyhub.dto.LoginRequest;
import com.surveyhub.dto.UserResponse;
import com.surveyhub.exception.DuplicateUserException;
import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.model.User;
import com.surveyhub.repository.UserRepository;
import com.surveyhub.util.AuthValidator;
import com.surveyhub.util.PasswordUtils;

import java.sql.SQLException;
import java.util.Locale;

public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this(new UserRepository());
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserResponse register(
            RegisterRequest request
    ) throws SQLException {

        AuthValidator.validateRegistration(request);

        String username = request.getUsername();

        String email = request.getEmail()
                .toLowerCase(Locale.ROOT);

        if (userRepository.findByUsername(username).isPresent()) {
            throw new DuplicateUserException(
                    "Username is already taken"
            );
        }

        if (userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateUserException(
                    "Email is already registered"
            );
        }

        String passwordHash = PasswordUtils.hashPassword(
                request.getPassword()
        );

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);

        try {
            User savedUser = userRepository.save(user);

            return UserResponse.fromUser(savedUser);

        } catch (SQLException e) {

            if ("23505".equals(e.getSQLState())) {
                throw new DuplicateUserException(
                        "Username or email is already registered"
                );
            }

            throw e;
        }
    }

    public UserResponse login(
            LoginRequest request
    ) throws SQLException {

        AuthValidator.validateLogin(request);

        String email = request.getEmail()
                .toLowerCase(Locale.ROOT);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new AuthenticationException(
                                "Invalid email or password"
                        )
                );

        boolean validPassword = PasswordUtils.verifyPassword(
                request.getPassword(),
                user.getPasswordHash()
        );

        if (!validPassword) {
            throw new AuthenticationException(
                    "Invalid email or password"
            );
        }

        return UserResponse.fromUser(user);
    }

    public UserResponse getCurrentUser(
            Long userId
    ) throws SQLException {

        if (userId == null || userId <= 0) {
            throw new AuthenticationException(
                    "Authentication required"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new AuthenticationException(
                                "User no longer exists"
                        )
                );

        return UserResponse.fromUser(user);
    }
}