package com.ems.dto.response;

import com.ems.enums.LeaveStatus;
import com.ems.enums.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for leave response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveResponse {
    
    private Long id;
    
    /**
     * Employee information
     */
    private Long employeeId;
    private String employeeName;
    
    /**
     * Leave details
     */
    private LeaveType leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer numberOfDays;
    private String reason;
    
    /**
     * Status information
     */
    private LeaveStatus status;
    
    /**
     * Approval information
     */
    private String approvedByName;
    private LocalDateTime approvedDate;
    
    /**
     * Rejection information
     */
    private String rejectionReason;
    
    /**
     * Audit information
     */
    private LocalDateTime createdAt;
}