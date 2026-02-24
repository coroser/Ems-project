package com.ems.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT Token Provider for generating and validating JWT tokens
 * Handles token creation, parsing, and validation
 */
@Component
public class JwtTokenProvider {
    
    /**
     * Secret key for signing JWT tokens
     * Loaded from application.properties
     */
    @Value("${jwt.secret}")
    private String jwtSecret;
    
    /**
     * Token expiration time in milliseconds
     * Loaded from application.properties (default: 24 hours)
     */
    @Value("${jwt.expiration}")
    private long jwtExpiration;
    
    /**
     * Generate JWT token from authentication object
     * @param authentication Spring Security authentication object
     * @return JWT token string
     */
    public String generateToken(Authentication authentication) {
        // Get authenticated user details
        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();
        
        // Current date/time
        Date now = new Date();
        
        // Calculate expiration date
        Date expiryDate = new Date(now.getTime() + jwtExpiration);
        
        // Create secret key from configured secret
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        // Build and return JWT token
        return Jwts.builder()
                .setSubject(userPrincipal.getUsername()) // Set username as subject
                .setIssuedAt(now) // Set issue time
                .setExpiration(expiryDate) // Set expiration time
                .signWith(key, SignatureAlgorithm.HS512) // Sign with secret key
                .compact();
    }
    
    /**
     * Extract username from JWT token
     * @param token JWT token string
     * @return Username extracted from token
     */
    public String getUsernameFromToken(String token) {
        // Create secret key from configured secret
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        
        // Parse token and extract claims
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
        
        // Return subject (username)
        return claims.getSubject();
    }
    
    /**
     * Validate JWT token
     * Checks signature, expiration, and format
     * @param token JWT token string
     * @return true if token is valid, false otherwise
     */
    public boolean validateToken(String token) {
        try {
            // Create secret key from configured secret
            SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
            
            // Parse and validate token
            Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token);
            
            return true;
        } catch (SignatureException ex) {
            // Invalid JWT signature
            System.err.println("Invalid JWT signature: " + ex.getMessage());
        } catch (MalformedJwtException ex) {
            // Invalid JWT token format
            System.err.println("Invalid JWT token: " + ex.getMessage());
        } catch (ExpiredJwtException ex) {
            // JWT token has expired
            System.err.println("Expired JWT token: " + ex.getMessage());
        } catch (UnsupportedJwtException ex) {
            // JWT token is not supported
            System.err.println("Unsupported JWT token: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            // JWT claims string is empty
            System.err.println("JWT claims string is empty: " + ex.getMessage());
        }
        
        return false;
    }
}