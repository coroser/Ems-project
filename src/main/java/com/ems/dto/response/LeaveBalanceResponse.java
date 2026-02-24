package com.ems.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for leave balance response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveBalanceResponse {
    
    /**
     * Employee information
     */
    private Long employeeId;
    private String employeeName;
    
    /**
     * Annual leave balance
     */
    private Integer totalAnnualLeave;
    private Integer usedAnnualLeave;
    private Integer remainingAnnualLeave;
    
    /**
     * Sick leave balance
     */
    private Integer totalSickLeave;
    private Integer usedSickLeave;
    private Integer remainingSickLeave;
    
    /**
     * Casual leave balance
     */
    private Integer totalCasualLeave;
    private Integer usedCasualLeave;
    private Integer remainingCasualLeave;
    
    /**
     * Year for which this balance applies
     */
    private Integer year;
}