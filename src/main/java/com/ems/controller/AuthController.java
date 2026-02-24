package com.ems.controller;

import com.ems.dto.request.LoginRequest;
import com.ems.dto.request.RegisterRequest;
import com.ems.dto.response.ApiResponse;
import com.ems.dto.response.JwtResponse;
import com.ems.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for authentication endpoints
 * Handles user login and registration
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    @Autowired
    private AuthService authService;
    
    /**
     * Login endpoint
     * POST /api/auth/login
     * Public access - no authentication required
     * 
     * @param request Login credentials (username and password)
     * @return JWT token and user details
     * 
     * Response Codes:
     * 200 OK - Login successful
     * 400 Bad Request - Validation errors
     * 401 Unauthorized - Invalid credentials
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<JwtResponse>> login(
            @Valid @RequestBody LoginRequest request) {
        
        // Authenticate user and generate JWT token
        JwtResponse jwtResponse = authService.login(request);
        
        // Return success response with JWT token
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Login successful", jwtResponse)
        );
    }
    
    /**
     * Register new user endpoint
     * POST /api/auth/register
     * Requires ADMIN role
     * 
     * @param request User registration details
     * @return Success message
     * 
     * Response Codes:
     * 201 Created - User registered successfully
     * 400 Bad Request - Validation errors or username/email already exists
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have ADMIN role
     */
    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')") // Only admins can register new users
    public ResponseEntity<ApiResponse<String>> register(
            @Valid @RequestBody RegisterRequest request) {
        
        // Register new user
        authService.register(request);
        
        // Return success response
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "User registered successfully", null));
    }
}