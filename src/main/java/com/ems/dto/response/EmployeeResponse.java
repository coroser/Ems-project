package com.ems.dto.response;

import com.ems.enums.Gender;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for employee response
 * Contains employee information to be sent to client
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {
    
    private Long id;
    private String employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String designation;
    
    /**
     * Salary might be hidden for regular employees viewing others
     */
    private BigDecimal salary;
    
    private LocalDate joiningDate;
    
    /**
     * Address information
     */
    private String street;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    
    /**
     * Department information (nested response)
     */
    private DepartmentResponse department;
    
    /**
     * Manager information
     */
    private String managerName;
    private Long managerId;
    
    /**
     * Audit information
     */
    private LocalDateTime createdAt;
    
    /**
     * Helper method to get full name
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }
}