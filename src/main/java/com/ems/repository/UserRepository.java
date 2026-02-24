package com.ems.repository;

import com.ems.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for User entity
 * JpaRepository provides CRUD operations
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    /**
     * Find user by username
     * Used for authentication
     * @param username Username to search
     * @return Optional containing user if found
     */
    Optional<User> findByUsername(String username);
    
    /**
     * Find user by email
     * Used for validation (email uniqueness)
     * @param email Email to search
     * @return Optional containing user if found
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Check if username exists
     * Used for validation during registration
     * @param username Username to check
     * @return true if username exists
     */
    Boolean existsByUsername(String username);
    
    /**
     * Check if email exists
     * Used for validation during registration
     * @param email Email to check
     * @return true if email exists
     */
    Boolean existsByEmail(String email);
}