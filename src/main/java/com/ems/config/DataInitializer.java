package com.ems.config;

import com.ems.entity.Role;
import com.ems.entity.User;
import com.ems.enums.RoleType;
import com.ems.repository.RoleRepository;
import com.ems.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.HashSet;

/**
 * Data initializer to create default roles and admin user
 * Runs on application startup
 * This is useful for first-time setup
 */
@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * Execute initialization logic
     * Creates default roles and admin user if they don't exist
     */
    @Override
    public void run(String... args) throws Exception {
        
        System.out.println("========================================");
        System.out.println("Starting Data Initialization...");
        System.out.println("========================================");
        
        // Initialize roles
        initializeRoles();
        
        // Initialize default admin user
        initializeAdminUser();
        
        System.out.println("========================================");
        System.out.println("Data Initialization Completed!");
        System.out.println("========================================\n");
    }
    
    /**
     * Create default roles if they don't exist
     */
    private void initializeRoles() {
        System.out.println("Initializing Roles...");
        
        // Check and create each role
        Arrays.asList(RoleType.values()).forEach(roleType -> {
            if (!roleRepository.existsByName(roleType)) {
                Role role = new Role();
                role.setName(roleType);
                role.setDescription(getRoleDescription(roleType));
                roleRepository.save(role);
                System.out.println("Created role: " + roleType);
            } else {
                System.out.println("Role already exists: " + roleType);
            }
        });
    }
    
    /**
     * Create default admin user if it doesn't exist
     */
    private void initializeAdminUser() {
        System.out.println("\nInitializing Admin User...");
        
        String adminUsername = "admin";
        String adminEmail = "admin@ems.com";
        String adminPassword = "admin123"; // Change this in production!
        
        // Check if admin user already exists
        if (!userRepository.existsByUsername(adminUsername)) {
            
            // Create admin user
            User adminUser = new User();
            adminUser.setUsername(adminUsername);
            adminUser.setEmail(adminEmail);
            adminUser.setPassword(passwordEncoder.encode(adminPassword));
            adminUser.setIsActive(true);
            
            // Assign ADMIN role
            Role adminRole = roleRepository.findByName(RoleType.ROLE_ADMIN)
                    .orElseThrow(() -> new RuntimeException("Admin role not found"));
            
            adminUser.setRoles(new HashSet<>(Arrays.asList(adminRole)));
            
            // Save admin user
            userRepository.save(adminUser);
            
            System.out.println("Admin user created successfully!");
            System.out.println("Username: " + adminUsername);
            System.out.println("Password: " + adminPassword);
            System.out.println("IMPORTANT: Change the admin password after first login!");
            
        } else {
            System.out.println("Admin user already exists.");
        }
    }
    
    /**
     * Get role description based on role type
     */
    private String getRoleDescription(RoleType roleType) {
        switch (roleType) {
            case ROLE_ADMIN:
                return "System administrator with full access";
            case ROLE_HR:
                return "Human Resources with employee and leave management access";
            case ROLE_MANAGER:
                return "Department manager with team management access";
            case ROLE_EMPLOYEE:
                return "Regular employee with basic access";
            default:
                return "Default role";
        }
    }
}