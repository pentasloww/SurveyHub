package com.surveyhub.service;

import com.surveyhub.dto.LoginRequest;
import com.surveyhub.dto.RegisterRequest;
import com.surveyhub.dto.UserResponse;
import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.DuplicateUserException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.model.User;
import com.surveyhub.repository.UserRepository;
import com.surveyhub.util.PasswordUtils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.sql.SQLException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private UserRepository userRepository;
    private AuthService authService;

    private static final String USERNAME = "test_user";
    private static final String EMAIL = "test@example.com";
    private static final String PASSWORD = "SurveyHub123!";

    @BeforeEach
    void setUp() {

        userRepository = mock(UserRepository.class);

        authService = new AuthService(userRepository);
    }

    private RegisterRequest createRegisterRequest() {

        return new RegisterRequest(
                USERNAME,
                EMAIL,
                PASSWORD
        );
    }

    private User createUser() {

        User user = new User();

        user.setId(1L);
        user.setUsername(USERNAME);
        user.setEmail(EMAIL);
        user.setPasswordHash(
                PasswordUtils.hashPassword(PASSWORD)
        );

        return user;
    }

    private void mockSuccessfulRegistration()
            throws SQLException {

        when(userRepository.findByUsername(USERNAME))
                .thenReturn(Optional.empty());

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {

                    User user = invocation.getArgument(0);

                    user.setId(1L);

                    return user;
                });
    }

    @Test
    void shouldRegisterUser() throws SQLException {

        mockSuccessfulRegistration();

        UserResponse response = authService.register(
                createRegisterRequest()
        );

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(USERNAME, response.getUsername());
        assertEquals(EMAIL, response.getEmail());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldHashPasswordBeforeSaving()
            throws SQLException {

        mockSuccessfulRegistration();

        authService.register(createRegisterRequest());

        ArgumentCaptor<User> captor =
                ArgumentCaptor.forClass(User.class);

        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertNotNull(savedUser.getPasswordHash());

        assertNotEquals(
                PASSWORD,
                savedUser.getPasswordHash()
        );

        assertTrue(
                PasswordUtils.verifyPassword(
                        PASSWORD,
                        savedUser.getPasswordHash()
                )
        );
    }

    @Test
    void shouldNormalizeEmailDuringRegistration()
            throws SQLException {

        mockSuccessfulRegistration();

        RegisterRequest request = new RegisterRequest(
                USERNAME,
                "TEST@EXAMPLE.COM",
                PASSWORD
        );

        UserResponse response =
                authService.register(request);

        assertEquals(EMAIL, response.getEmail());

        verify(userRepository).findByEmail(EMAIL);
    }

    @Test
    void shouldRejectDuplicateUsername()
            throws SQLException {

        when(userRepository.findByUsername(USERNAME))
                .thenReturn(Optional.of(new User()));

        assertThrows(
                DuplicateUserException.class,
                () -> authService.register(
                        createRegisterRequest()
                )
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    void shouldRejectDuplicateEmail()
            throws SQLException {

        when(userRepository.findByUsername(USERNAME))
                .thenReturn(Optional.empty());

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(new User()));

        assertThrows(
                DuplicateUserException.class,
                () -> authService.register(
                        createRegisterRequest()
                )
        );

        verify(userRepository, never())
                .save(any(User.class));
    }

    @Test
    void shouldHandleDatabaseUniqueConstraintViolation()
            throws SQLException {

        when(userRepository.findByUsername(USERNAME))
                .thenReturn(Optional.empty());

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(userRepository.save(any(User.class)))
                .thenThrow(
                        new SQLException(
                                "Duplicate user",
                                "23505"
                        )
                );

        assertThrows(
                DuplicateUserException.class,
                () -> authService.register(
                        createRegisterRequest()
                )
        );
    }

    @Test
    void shouldRejectInvalidUsername() {

        RegisterRequest request = new RegisterRequest(
                "ab",
                EMAIL,
                PASSWORD
        );

        assertThrows(
                ValidationException.class,
                () -> authService.register(request)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRejectInvalidEmail() {

        RegisterRequest request = new RegisterRequest(
                USERNAME,
                "invalid-email",
                PASSWORD
        );

        assertThrows(
                ValidationException.class,
                () -> authService.register(request)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRejectShortPassword() {

        RegisterRequest request = new RegisterRequest(
                USERNAME,
                EMAIL,
                "123"
        );

        assertThrows(
                ValidationException.class,
                () -> authService.register(request)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRejectNullRegistrationRequest() {

        assertThrows(
                ValidationException.class,
                () -> authService.register(null)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldLoginWithCorrectCredentials()
            throws SQLException {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(createUser()));

        UserResponse response = authService.login(
                new LoginRequest(EMAIL, PASSWORD)
        );

        assertEquals(1L, response.getId());
        assertEquals(USERNAME, response.getUsername());
        assertEquals(EMAIL, response.getEmail());
    }

    @Test
    void shouldRejectIncorrectPassword()
            throws SQLException {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(createUser()));

        AuthenticationException exception = assertThrows(
                AuthenticationException.class,
                () -> authService.login(
                        new LoginRequest(
                                EMAIL,
                                "WrongPassword123"
                        )
                )
        );

        assertEquals(
                "Invalid email or password",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectUnknownEmail()
            throws SQLException {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        AuthenticationException exception = assertThrows(
                AuthenticationException.class,
                () -> authService.login(
                        new LoginRequest(EMAIL, PASSWORD)
                )
        );

        assertEquals(
                "Invalid email or password",
                exception.getMessage()
        );
    }

    @Test
    void shouldNormalizeEmailDuringLogin()
            throws SQLException {

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(createUser()));

        UserResponse response = authService.login(
                new LoginRequest(
                        "TEST@EXAMPLE.COM",
                        PASSWORD
                )
        );

        assertEquals(EMAIL, response.getEmail());

        verify(userRepository).findByEmail(EMAIL);
    }

    @Test
    void shouldRejectEmptyLoginPassword() {

        assertThrows(
                ValidationException.class,
                () -> authService.login(
                        new LoginRequest(EMAIL, "")
                )
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldRejectNullLoginRequest() {

        assertThrows(
                ValidationException.class,
                () -> authService.login(null)
        );

        verifyNoInteractions(userRepository);
    }

    @Test
    void shouldPropagateDatabaseError()
            throws SQLException {

        when(userRepository.findByUsername(USERNAME))
                .thenThrow(
                        new SQLException("Database unavailable")
                );

        assertThrows(
                SQLException.class,
                () -> authService.register(
                        createRegisterRequest()
                )
        );
    }
}