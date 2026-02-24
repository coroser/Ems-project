package com.ems.security;

import com.ems.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of Spring Security's UserDetails interface
 * Represents authenticated user with their authorities/roles
 */
@Data
@AllArgsConstructor
public class UserDetailsImpl implements UserDetails {
    
    /**
     * User ID
     */
    private Long id;
    
    /**
     * Username for authentication
     */
    private String username;
    
    /**
     * Email address
     */
    private String email;
    
    /**
     * Encrypted password
     */
    private String password;
    
    /**
     * List of granted authorities (roles)
     */
    private Collection<? extends GrantedAuthority> authorities;
    
    /**
     * Build UserDetailsImpl from User entity
     * Converts User roles to Spring Security authorities
     * @param user User entity
     * @return UserDetailsImpl instance
     */
    public static UserDetailsImpl build(User user) {
        // Convert Role entities to GrantedAuthority objects
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName().name()))
                .collect(Collectors.toList());
        
        return new UserDetailsImpl(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                authorities
        );
    }
    
    /**
     * Get user authorities (roles)
     * Required by UserDetails interface
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }
    
    /**
     * Get password
     * Required by UserDetails interface
     */
    @Override
    public String getPassword() {
        return password;
    }
    
    /**
     * Get username
     * Required by UserDetails interface
     */
    @Override
    public String getUsername() {
        return username;
    }
    
    /**
     * Check if account is non-expired
     * Always returns true (we don't implement account expiration)
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    /**
     * Check if account is non-locked
     * Always returns true (we don't implement account locking)
     */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }
    
    /**
     * Check if credentials are non-expired
     * Always returns true (we don't implement credential expiration)
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    /**
     * Check if account is enabled
     * Always returns true (we use isActive flag in User entity instead)
     */
    @Override
    public boolean isEnabled() {
        return true;
    }
}