package com.ems.dto.request;

import com.ems.enums.LeaveType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for applying leave
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeaveRequest {
    
    /**
     * Type of leave being applied
     */
    @NotNull(message = "Leave type is required")
    private LeaveType leaveType;
    
    /**
     * Start date must be present or future
     * @FutureOrPresent ensures date is not in the past
     */
    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date cannot be in the past")
    private LocalDate startDate;
    
    /**
     * End date is required
     */
    @NotNull(message = "End date is required")
    private LocalDate endDate;
    
    /**
     * Reason for leave (max 500 characters)
     */
    @NotBlank(message = "Reason is required")
    @Size(max = 500, message = "Reason cannot exceed 500 characters")
    private String reason;
    
    /**
     * Custom validation: end date must be after or equal to start date
     * This is implemented in the service layer
     */
}