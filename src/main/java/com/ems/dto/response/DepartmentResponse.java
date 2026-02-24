package com.ems.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO for department response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponse {
    
    private Long id;
    private String departmentCode;
    private String departmentName;
    private String description;
    private String location;
    
    /**
     * Manager information
     */
    private String managerName;
    private Long managerId;
    
    /**
     * Total number of employees in department
     */
    private Integer totalEmployees;
    
    /**
     * Audit information
     */
    private LocalDateTime createdAt;
}