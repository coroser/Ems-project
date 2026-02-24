package com.ems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main application class for Employee Management System
 * Entry point for the Spring Boot application
 * 
 * @SpringBootApplication combines:
 * - @Configuration: Tags the class as a source of bean definitions
 * - @EnableAutoConfiguration: Enables Spring Boot's auto-configuration
 * - @ComponentScan: Enables component scanning in the package
 * 
 * @EnableJpaAuditing enables automatic auditing features
 * (CreationTimestamp and UpdateTimestamp annotations in entities)
 */
@SpringBootApplication
@EnableJpaAuditing
public class EmsApplication {
    
    /**
     * Main method - application entry point
     * @param args Command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(EmsApplication.class, args);
        
        System.out.println("\n==============================================");
        System.out.println("Employee Management System Started Successfully");
        System.out.println("==============================================");
        System.out.println("Server running at: http://localhost:8080");
        System.out.println("API Base URL: http://localhost:8080/api");
        System.out.println("==============================================\n");
    }
}