package com.ems.service;

import com.ems.dto.request.LoginRequest;
import com.ems.dto.request.RegisterRequest;
import com.ems.dto.response.JwtResponse;
import com.ems.entity.Role;
import com.ems.entity.User;
import com.ems.enums.RoleType;
import com.ems.exception.BusinessException;
import com.ems.repository.RoleRepository;
import com.ems.repository.UserRepository;
import com.ems.security.JwtTokenProvider;
import com.ems.security.UserDetailsImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service for authentication and user registration
 * Handles login, registration, and JWT token generation
 */
@Service
@Transactional
public class AuthService {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtTokenProvider jwtTokenProvider;
    
    /**
     * Authenticate user and generate JWT token
     * @param request Login credentials
     * @return JWT response with token and user details
     */
    public JwtResponse login(LoginRequest request) {
        // Authenticate user using Spring Security
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
        
        // Set authentication in security context
        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        // Generate JWT token
        String jwt = jwtTokenProvider.generateToken(authentication);
        
        // Get authenticated user details
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        // Extract role names
        List<String> roles = userDetails.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.toList());
        
        // Return JWT response
        return new JwtResponse(
                jwt,
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail(),
                roles
        );
    }
    
    /**
     * Register new user (Admin only)
     * @param request Registration details
     */
    public void register(RegisterRequest request) {
        // Validate username uniqueness
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already exists");
        }
        
        // Validate email uniqueness
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists");
        }
        
        // Create new user
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        
        // Encode password using BCrypt
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        
        // Set roles
        Set<Role> roles = new HashSet<>();
        for (RoleType roleType : request.getRoles()) {
            Role role = roleRepository.findByName(roleType)
                    .orElseThrow(() -> new BusinessException(
                            "Role not found: " + roleType));
            roles.add(role);
        }
        user.setRoles(roles);
        
        // Set user as active
        user.setIsActive(true);
        
        // Save user to database
        userRepository.save(user);
    }
    
    /**
     * Get currently authenticated user
     * @return User entity
     */
    public User getCurrentUser() {
        // Get authentication from security context
        Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException("No authenticated user found");
        }
        
        // Get username from authentication
        String username = authentication.getName();
        
        // Find and return user
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException(
                        "User not found: " + username));
    }
}