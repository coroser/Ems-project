package com.ems.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating or updating department
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentRequest {
    
    /**
     * Unique department code (e.g., "IT", "HR")
     */
    @NotBlank(message = "Department code is required")
    private String departmentCode;
    
    /**
     * Full department name
     */
    @NotBlank(message = "Department name is required")
    private String departmentName;
    
    /**
     * Optional department description
     */
    private String description;
    
    /**
     * Optional department location
     */
    private String location;
    
    /**
     * Optional manager ID
     */
    private Long managerId;
}