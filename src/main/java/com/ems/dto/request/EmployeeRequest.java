package com.ems.dto.request;

import com.ems.enums.Gender;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO for creating or updating employee
 * Contains all employee information with validation rules
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeRequest {
    
    /**
     * Unique employee identifier
     */
    @NotBlank(message = "Employee ID is required")
    private String employeeId;
    
    /**
     * First name is required
     */
    @NotBlank(message = "First name is required")
    @Size(max = 50, message = "First name cannot exceed 50 characters")
    private String firstName;
    
    /**
     * Last name is required
     */
    @NotBlank(message = "Last name is required")
    @Size(max = 50, message = "Last name cannot exceed 50 characters")
    private String lastName;
    
    /**
     * Email must be valid and unique
     */
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    /**
     * Phone number validation: must be exactly 10 digits
     * Pattern uses regex to ensure numeric input
     */
    @Pattern(regexp = "^[0-9]{10}$", message = "Phone number should be 10 digits")
    private String phone;
    
    /**
     * Date of birth must be in the past
     */
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;
    
    /**
     * Gender from enum
     */
    private Gender gender;
    
    /**
     * Job designation is required
     */
    @NotBlank(message = "Designation is required")
    private String designation;
    
    /**
     * Salary must be positive
     */
    @Positive(message = "Salary must be positive")
    private BigDecimal salary;
    
    /**
     * Joining date is required
     */
    @NotNull(message = "Joining date is required")
    private LocalDate joiningDate;
    
    /**
     * Address fields (optional)
     */
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    
    /**
     * Department ID is required
     */
    @NotNull(message = "Department ID is required")
    private Long departmentId;
    
    /**
     * Manager ID is optional (CEO/top-level employees won't have a manager)
     */
    private Long managerId;
    
    /**
     * User ID to link with authentication account
     */
    private Long userId;
}