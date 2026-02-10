package com.example.integration;

import com.example.SpringbootJwtAuthApplication;
import com.example.config.TestSecurityConfig;
import com.example.model.User;
import com.example.service.UserService;
import com.example.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = {SpringbootJwtAuthApplication.class, TestSecurityConfig.class}, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class AuthIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
        // Clear users before each test
        userService.findAll().forEach(user -> {
            // In a real application, you might have a delete method
            // For this in-memory implementation, we'll just start fresh
        });
    }

    @Test
    void testRegisterAndLoginIntegration() {
        // Test registration
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("username", "integrationuser");
        registerRequest.put("email", "integration@example.com");
        registerRequest.put("password", "password123");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> registerEntity = new HttpEntity<>(registerRequest, headers);

        ResponseEntity<Map> registerResponse = restTemplate.postForEntity(
                baseUrl + "/api/auth/register", registerEntity, Map.class);

        assertEquals(HttpStatus.CREATED, registerResponse.getStatusCode());
        assertNotNull(registerResponse.getBody());
        assertEquals("User registered successfully", registerResponse.getBody().get("message"));
        String token = (String) registerResponse.getBody().get("token");
        assertNotNull(token);

        // Test login with the registered user
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("username", "integrationuser");
        loginRequest.put("password", "password123");

        HttpEntity<Map<String, String>> loginEntity = new HttpEntity<>(loginRequest, headers);

        ResponseEntity<Map> loginResponse = restTemplate.postForEntity(
                baseUrl + "/api/auth/login", loginEntity, Map.class);

        assertEquals(HttpStatus.OK, loginResponse.getStatusCode());
        assertNotNull(loginResponse.getBody());
        assertEquals("Login successful", loginResponse.getBody().get("message"));
        String loginToken = (String) loginResponse.getBody().get("token");
        assertNotNull(loginToken);

        // Test profile access with valid token
        HttpHeaders profileHeaders = new HttpHeaders();
        profileHeaders.setBearerAuth(loginToken);
        HttpEntity<String> profileEntity = new HttpEntity<>(profileHeaders);

        ResponseEntity<Map> profileResponse = restTemplate.exchange(
                baseUrl + "/api/auth/profile", HttpMethod.GET, profileEntity, Map.class);

        assertEquals(HttpStatus.OK, profileResponse.getStatusCode());
        assertNotNull(profileResponse.getBody());
        assertEquals("Profile data", profileResponse.getBody().get("message"));
    }

    @Test
    void testLoginWithWrongPassword() {
        // First register a user
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("username", "testuser");
        registerRequest.put("email", "test@example.com");
        registerRequest.put("password", "correctpassword");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> registerEntity = new HttpEntity<>(registerRequest, headers);

        restTemplate.postForEntity(baseUrl + "/api/auth/register", registerEntity, Map.class);

        // Try to login with wrong password
        Map<String, String> loginRequest = new HashMap<>();
        loginRequest.put("username", "testuser");
        loginRequest.put("password", "wrongpassword");

        HttpEntity<Map<String, String>> loginEntity = new HttpEntity<>(loginRequest, headers);

        ResponseEntity<Map> loginResponse = restTemplate.postForEntity(
                baseUrl + "/api/auth/login", loginEntity, Map.class);

        assertEquals(HttpStatus.UNAUTHORIZED, loginResponse.getStatusCode());
        assertEquals("Invalid credentials", loginResponse.getBody().get("message"));
    }

    @Test
    void testProfileAccessWithoutToken() {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/api/auth/profile", HttpMethod.GET, entity, Map.class);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Access token required", response.getBody().get("message"));
    }

    @Test
    void testProfileAccessWithInvalidToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth("invalidtoken");
        HttpEntity<String> entity = new HttpEntity<>(headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/api/auth/profile", HttpMethod.GET, entity, Map.class);

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Invalid or expired token", response.getBody().get("message"));
    }

    @Test
    void testRegisterDuplicateUser() {
        // Register first user
        Map<String, String> registerRequest = new HashMap<>();
        registerRequest.put("username", "duplicateuser");
        registerRequest.put("email", "duplicate@example.com");
        registerRequest.put("password", "password123");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Map<String, String>> registerEntity = new HttpEntity<>(registerRequest, headers);

        restTemplate.postForEntity(baseUrl + "/api/auth/register", registerEntity, Map.class);

        // Try to register with same username
        ResponseEntity<Map> response = restTemplate.postForEntity(
                baseUrl + "/api/auth/register", registerEntity, Map.class);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("User already exists", response.getBody().get("message"));
    }
}