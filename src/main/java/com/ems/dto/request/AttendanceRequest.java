package com.ems.dto.request;

import com.ems.enums.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for updating attendance (admin/HR use)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceRequest {
    
    /**
     * Date of attendance
     */
    private LocalDate date;
    
    /**
     * Check-in time
     */
    private LocalTime checkInTime;
    
    /**
     * Check-out time
     */
    private LocalTime checkOutTime;
    
    /**
     * Attendance status
     */
    private AttendanceStatus status;
    
    /**
     * Optional remarks
     */
    private String remarks;
}