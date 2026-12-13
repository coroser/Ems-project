package com.ems.controller;

import com.ems.BaseIntegrationTest;
import com.ems.dto.request.LoginRequest;
import com.ems.dto.request.RegisterRequest;
import com.ems.enums.RoleType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.HashSet;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Authentication endpoints
 * Tests login and registration functionality
 */
@DisplayName("Authentication API Tests")
public class AuthControllerIntegrationTest extends BaseIntegrationTest {
    
    @Test
    @DisplayName("Should login successfully with valid credentials")
    public void testLogin_Success() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("admin123");
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Login successful")))
                .andExpect(jsonPath("$.data.token", notNullValue()))
                .andExpect(jsonPath("$.data.username", is("admin")))
                .andExpect(jsonPath("$.data.email", is("admin@test.com")))
                .andExpect(jsonPath("$.data.roles", hasItem("ROLE_ADMIN")));
    }
    
    @Test
    @DisplayName("Should fail login with invalid credentials")
    public void testLogin_InvalidCredentials() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        loginRequest.setPassword("wrongpassword");
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    @DisplayName("Should fail login with non-existent user")
    public void testLogin_NonExistentUser() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("nonexistent");
        loginRequest.setPassword("password123");
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isUnauthorized());
    }
    
    @Test
    @DisplayName("Should fail login with missing username")
    public void testLogin_MissingUsername() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setPassword("password123");
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Validation failed")));
    }
    
    @Test
    @DisplayName("Should fail login with missing password")
    public void testLogin_MissingPassword() throws Exception {
        // Arrange
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("admin");
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Validation failed")));
    }
    
    @Test
    @DisplayName("Should register new user successfully as admin")
    public void testRegister_Success() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("newuser@test.com");
        registerRequest.setPassword("password123");
        
        Set<RoleType> roles = new HashSet<>();
        roles.add(RoleType.ROLE_EMPLOYEE);
        registerRequest.setRoles(roles);
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                .header("Authorization", getAuthHeader(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("User registered successfully")));
    }
    
    @Test
    @DisplayName("Should fail registration with duplicate username")
    public void testRegister_DuplicateUsername() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("admin"); // Already exists
        registerRequest.setEmail("newemail@test.com");
        registerRequest.setPassword("password123");
        
        Set<RoleType> roles = new HashSet<>();
        roles.add(RoleType.ROLE_EMPLOYEE);
        registerRequest.setRoles(roles);
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                .header("Authorization", getAuthHeader(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Username already exists")));
    }
    
    @Test
    @DisplayName("Should fail registration with duplicate email")
    public void testRegister_DuplicateEmail() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("admin@test.com"); // Already exists
        registerRequest.setPassword("password123");
        
        Set<RoleType> roles = new HashSet<>();
        roles.add(RoleType.ROLE_EMPLOYEE);
        registerRequest.setRoles(roles);
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                .header("Authorization", getAuthHeader(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Email already exists")));
    }
    
    @Test
    @DisplayName("Should fail registration without admin role")
    public void testRegister_Unauthorized() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("newuser@test.com");
        registerRequest.setPassword("password123");
        
        Set<RoleType> roles = new HashSet<>();
        roles.add(RoleType.ROLE_EMPLOYEE);
        registerRequest.setRoles(roles);
        
        // Act & Assert - Using employee token
        mockMvc.perform(post("/api/auth/register")
                .header("Authorization", getAuthHeader(employeeToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isForbidden());
    }
    
    @Test
    @DisplayName("Should fail registration with invalid email format")
    public void testRegister_InvalidEmail() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("invalidemail"); // Invalid format
        registerRequest.setPassword("password123");
        
        Set<RoleType> roles = new HashSet<>();
        roles.add(RoleType.ROLE_EMPLOYEE);
        registerRequest.setRoles(roles);
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                .header("Authorization", getAuthHeader(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Validation failed")));
    }
    
    @Test
    @DisplayName("Should fail registration with short password")
    public void testRegister_ShortPassword() throws Exception {
        // Arrange
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("newuser@test.com");
        registerRequest.setPassword("12345"); // Too short
        
        Set<RoleType> roles = new HashSet<>();
        roles.add(RoleType.ROLE_EMPLOYEE);
        registerRequest.setRoles(roles);
        
        // Act & Assert
        mockMvc.perform(post("/api/auth/register")
                .header("Authorization", getAuthHeader(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", is("Validation failed")));
    }
}