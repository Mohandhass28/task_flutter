package com.example.controller;

import com.example.model.User;
import com.example.service.UserService;
import com.example.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegister_Success() {
        // Arrange
        AuthController.RegisterRequest request = new AuthController.RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPassword("password123");

        User newUser = new User();
        newUser.setId(1L);
        newUser.setUsername("testuser");
        newUser.setEmail("test@example.com");

        when(userService.existsByUsername("testuser")).thenReturn(false);
        when(userService.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userService.save(any(User.class))).thenReturn(newUser);
        when(jwtUtil.generateToken("testuser", "test@example.com")).thenReturn("jwtToken");

        // Act
        ResponseEntity<?> response = authController.register(request);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody() instanceof Map);
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("User registered successfully", responseBody.get("message"));
        assertEquals("jwtToken", responseBody.get("token"));
        assertNotNull(responseBody.get("user"));
    }

    @Test
    void testRegister_MissingFields() {
        // Arrange
        AuthController.RegisterRequest request = new AuthController.RegisterRequest();
        request.setUsername("testuser");
        // Missing email and password

        // Act
        ResponseEntity<?> response = authController.register(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("All fields are required", responseBody.get("message"));
    }

    @Test
    void testRegister_UserAlreadyExists() {
        // Arrange
        AuthController.RegisterRequest request = new AuthController.RegisterRequest();
        request.setUsername("testuser");
        request.setEmail("test@example.com");
        request.setPassword("password123");

        when(userService.existsByUsername("testuser")).thenReturn(true);

        // Act
        ResponseEntity<?> response = authController.register(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("User already exists", responseBody.get("message"));
    }

    @Test
    void testLogin_Success() {
        // Arrange
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        request.setPassword("password123");

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("hashedPassword");

        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(jwtUtil.generateToken("testuser", "test@example.com")).thenReturn("jwtToken");

        // Act
        ResponseEntity<?> response = authController.login(request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("Login successful", responseBody.get("message"));
        assertEquals("jwtToken", responseBody.get("token"));
        assertNotNull(responseBody.get("user"));
    }

    @Test
    void testLogin_InvalidCredentials_WrongPassword() {
        // Arrange
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        request.setPassword("wrongpassword");

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("hashedPassword");

        when(userService.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongpassword", "hashedPassword")).thenReturn(false);

        // Act
        ResponseEntity<?> response = authController.login(request);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("Invalid credentials", responseBody.get("message"));
    }

    @Test
    void testLogin_InvalidCredentials_UserNotFound() {
        // Arrange
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("nonexistent");
        request.setPassword("password123");

        when(userService.findByUsername("nonexistent")).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = authController.login(request);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("Invalid credentials", responseBody.get("message"));
    }

    @Test
    void testLogin_MissingFields() {
        // Arrange
        AuthController.LoginRequest request = new AuthController.LoginRequest();
        request.setUsername("testuser");
        // Missing password

        // Act
        ResponseEntity<?> response = authController.login(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("Username and password are required", responseBody.get("message"));
    }

    @Test
    void testGetProfile_Success() {
        // Arrange
        String token = "validToken";
        String authorizationHeader = "Bearer " + token;
        String username = "testuser";

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");

        when(jwtUtil.extractUsername(token)).thenReturn(username);
        when(userService.findByUsername(username)).thenReturn(Optional.of(user));

        // Act
        ResponseEntity<?> response = authController.getProfile(authorizationHeader);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("Profile data", responseBody.get("message"));
        assertNotNull(responseBody.get("user"));
    }

    @Test
    void testGetProfile_MissingToken() {
        // Arrange
        String authorizationHeader = null;

        // Act
        ResponseEntity<?> response = authController.getProfile(authorizationHeader);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("Access token required", responseBody.get("message"));
    }

    @Test
    void testGetProfile_InvalidTokenFormat() {
        // Arrange
        String authorizationHeader = "InvalidTokenFormat";

        // Act
        ResponseEntity<?> response = authController.getProfile(authorizationHeader);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("Access token required", responseBody.get("message"));
    }

    @Test
    void testGetProfile_InvalidToken() {
        // Arrange
        String token = "invalidToken";
        String authorizationHeader = "Bearer " + token;

        when(jwtUtil.extractUsername(token)).thenReturn("invaliduser");
        when(userService.findByUsername("invaliduser")).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = authController.getProfile(authorizationHeader);

        // Assert
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        Map<String, Object> responseBody = (Map<String, Object>) response.getBody();
        assertEquals("Invalid or expired token", responseBody.get("message"));
    }
}