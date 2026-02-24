package com.ems.dto.response;

import com.ems.enums.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for attendance response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponse {
    
    private Long id;
    
    /**
     * Employee information
     */
    private Long employeeId;
    private String employeeName;
    
    /**
     * Attendance details
     */
    private LocalDate date;
    private LocalTime checkInTime;
    private LocalTime checkOutTime;
    private AttendanceStatus status;
    
    /**
     * Working time information
     */
    private Long workingMinutes;
    private String workingHours; // Formatted as "8h 30m"
    
    /**
     * Optional remarks
     */
    private String remarks;
}