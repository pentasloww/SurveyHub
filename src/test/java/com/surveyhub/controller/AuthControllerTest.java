package com.surveyhub.controller;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.surveyhub.dto.LoginRequest;
import com.surveyhub.dto.RegisterRequest;
import com.surveyhub.dto.UserResponse;
import com.surveyhub.exception.AuthenticationException;
import com.surveyhub.exception.DuplicateUserException;
import com.surveyhub.exception.ValidationException;
import com.surveyhub.service.AuthService;
import com.surveyhub.service.SessionService;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    private HttpServer server;
    private HttpClient client;
    private AuthService authService;
    private SessionService sessionService;
    private String baseUrl;

    private static final String REGISTER_JSON = """
            {
                "username": "test_user",
                "email": "test@example.com",
                "password": "TestPassword123!"
            }
            """;

    private static final String LOGIN_JSON = """
            {
                "email": "test@example.com",
                "password": "TestPassword123!"
            }
            """;

    @BeforeEach
    void setUp() throws Exception {

        authService = mock(AuthService.class);
        sessionService = new SessionService();

        server = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0),
                0
        );

        server.createContext(
                "/api/auth/",
                new AuthController(authService, sessionService)
        );

        server.start();

        baseUrl = "http://127.0.0.1:"
                + server.getAddress().getPort();

        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void shouldRegisterUser() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(createUser());

        var response = post("/register", REGISTER_JSON);

        assertEquals(201, response.statusCode());

        JsonObject json = parse(response);

        assertEquals(1L, json.get("id").getAsLong());
        assertEquals("test_user",
                json.get("username").getAsString());
        assertEquals("test@example.com",
                json.get("email").getAsString());
    }

    @Test
    void shouldNotExposePassword() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenReturn(createUser());

        var response = post("/register", REGISTER_JSON);

        assertEquals(201, response.statusCode());

        JsonObject json = parse(response);

        assertFalse(json.has("password"));
        assertFalse(json.has("passwordHash"));
        assertFalse(json.has("password_hash"));
    }

    @Test
    void shouldRejectDuplicateUser() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new DuplicateUserException(
                        "Email is already registered"
                ));

        var response = post("/register", REGISTER_JSON);

        assertEquals(409, response.statusCode());
    }

    @Test
    void shouldRejectInvalidRegistration() throws Exception {

        when(authService.register(any(RegisterRequest.class)))
                .thenThrow(new ValidationException(
                        "Invalid email address"
                ));

        var response = post("/register", REGISTER_JSON);

        assertEquals(400, response.statusCode());
    }

    @Test
    void shouldRejectMalformedJson() throws Exception {

        var response = post("/register", "{\"email\":");

        assertEquals(400, response.statusCode());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {

        mockSuccessfulLogin();

        var response = post("/login", LOGIN_JSON);

        assertEquals(200, response.statusCode());

        assertEquals(
                "test_user",
                parse(response).get("username").getAsString()
        );
    }

    @Test
    void shouldCreateSessionCookie() throws Exception {

        mockSuccessfulLogin();

        var response = post("/login", LOGIN_JSON);

        String cookie = getCookie(response);

        assertTrue(cookie.startsWith("surveyhub_session="));
        assertTrue(cookie.contains("HttpOnly"));
        assertTrue(cookie.contains("SameSite=Lax"));
        assertTrue(cookie.contains("Path=/"));
        assertTrue(cookie.contains("Max-Age=86400"));
    }

    @Test
    void shouldRejectIncorrectCredentials() throws Exception {

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new AuthenticationException(
                        "Invalid email or password"
                ));

        var response = post("/login", LOGIN_JSON);

        assertEquals(401, response.statusCode());

        assertEquals(
                "Invalid email or password",
                parse(response).get("error").getAsString()
        );

        assertTrue(response.headers()
                .firstValue("Set-Cookie").isEmpty());
    }

    @Test
    void shouldReturnCurrentUser() throws Exception {

        mockSuccessfulLogin();

        when(authService.getCurrentUser(1L))
                .thenReturn(createUser());

        String cookie = loginAndGetCookie();

        var response = get("/me", cookie);

        assertEquals(200, response.statusCode());

        assertEquals(
                1L,
                parse(response).get("id").getAsLong()
        );

        verify(authService).getCurrentUser(1L);
    }

    @Test
    void shouldRejectUnauthenticatedRequest() throws Exception {

        var response = get("/me", null);

        assertEquals(401, response.statusCode());

        assertEquals(
                "Authentication required",
                parse(response).get("error").getAsString()
        );

        verifyNoInteractions(authService);
    }

    @Test
    void shouldRejectInvalidSessionToken() throws Exception {

        var response = get(
                "/me",
                "surveyhub_session=invalid-token"
        );

        assertEquals(401, response.statusCode());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldLogoutSuccessfully() throws Exception {

        mockSuccessfulLogin();

        String cookie = loginAndGetCookie();

        var response = request(
                "POST", "/logout", null, cookie
        );

        assertEquals(200, response.statusCode());

        assertEquals(
                "Successfully logged out",
                parse(response).get("message").getAsString()
        );
    }

    @Test
    void shouldClearCookieAfterLogout() throws Exception {

        mockSuccessfulLogin();

        String cookie = loginAndGetCookie();

        var response = request(
                "POST", "/logout", null, cookie
        );

        assertTrue(getCookie(response).contains("Max-Age=0"));
    }

    @Test
    void shouldInvalidateSessionAfterLogout() throws Exception {

        mockSuccessfulLogin();

        when(authService.getCurrentUser(1L))
                .thenReturn(createUser());

        String cookie = loginAndGetCookie();

        assertEquals(
                200,
                get("/me", cookie).statusCode()
        );

        assertEquals(
                200,
                request("POST", "/logout", null, cookie)
                        .statusCode()
        );

        assertEquals(
                401,
                get("/me", cookie).statusCode()
        );
    }

    @Test
    void shouldRejectUnsupportedHttpMethod() throws Exception {

        var response = get("/register", null);

        assertEquals(405, response.statusCode());

        assertEquals(
                "POST",
                response.headers()
                        .firstValue("Allow")
                        .orElse("")
        );
    }

    @Test
    void shouldReturnNotFoundForUnknownEndpoint() throws Exception {

        var response = get("/unknown", null);

        assertEquals(404, response.statusCode());
    }

    @Test
    void shouldRejectOversizedRequest() throws Exception {

        String largeBody = "a".repeat(20_000);

        var response = post("/register", largeBody);

        assertEquals(413, response.statusCode());

        verifyNoInteractions(authService);
    }

    @Test
    void shouldHandleDatabaseError() throws Exception {

        when(authService.login(any(LoginRequest.class)))
                .thenThrow(new SQLException(
                        "Database unavailable"
                ));

        var response = post("/login", LOGIN_JSON);

        assertEquals(500, response.statusCode());

        assertEquals(
                "Internal server error",
                parse(response).get("error").getAsString()
        );
    }

    @Test
    void shouldReturnJsonContentType() throws Exception {

        mockSuccessfulLogin();

        var response = post("/login", LOGIN_JSON);

        assertTrue(
                response.headers()
                        .firstValue("Content-Type")
                        .orElse("")
                        .contains("application/json")
        );
    }

    @Test
    void shouldDisableResponseCaching() throws Exception {

        mockSuccessfulLogin();

        var response = post("/login", LOGIN_JSON);

        assertEquals(
                "no-store",
                response.headers()
                        .firstValue("Cache-Control")
                        .orElse("")
        );
    }

    @Test
    void shouldRejectSessionForDeletedUser() throws Exception {

        mockSuccessfulLogin();

        when(authService.getCurrentUser(1L))
                .thenThrow(new AuthenticationException(
                        "User no longer exists"
                ));

        String cookie = loginAndGetCookie();

        var response = get("/me", cookie);

        assertEquals(401, response.statusCode());

        assertTrue(getCookie(response).contains("Max-Age=0"));

        assertEquals(
                401,
                get("/me", cookie).statusCode()
        );

        verify(authService, times(1)).getCurrentUser(1L);
    }

    private UserResponse createUser() {

        return new UserResponse(
                1L,
                "test_user",
                "test@example.com"
        );
    }

    private void mockSuccessfulLogin() throws SQLException {

        when(authService.login(any(LoginRequest.class)))
                .thenReturn(createUser());
    }

    private String loginAndGetCookie() throws Exception {

        var response = post("/login", LOGIN_JSON);

        assertEquals(200, response.statusCode());

        return getCookie(response).split(";", 2)[0];
    }

    private String getCookie(HttpResponse<String> response) {

        return response.headers()
                .firstValue("Set-Cookie")
                .orElseThrow();
    }

    private JsonObject parse(HttpResponse<String> response) {

        return JsonParser.parseString(response.body())
                .getAsJsonObject();
    }

    private HttpResponse<String> post(
            String path,
            String body
    ) throws Exception {

        return request("POST", path, body, null);
    }

    private HttpResponse<String> get(
            String path,
            String cookie
    ) throws Exception {

        return request("GET", path, null, cookie);
    }

    private HttpResponse<String> request(
            String method,
            String path,
            String body,
            String cookie
    ) throws Exception {

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/auth" + path));

        if (cookie != null) {
            builder.header("Cookie", cookie);
        }

        if (body != null) {

            builder.header(
                    "Content-Type",
                    "application/json"
            );

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.ofString(body)
            );

        } else {

            builder.method(
                    method,
                    HttpRequest.BodyPublishers.noBody()
            );
        }

        return client.send(
                builder.build(),
                HttpResponse.BodyHandlers.ofString()
        );
    }
}