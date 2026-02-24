package com.ems.controller;

import com.ems.dto.request.AttendanceRequest;
import com.ems.dto.response.ApiResponse;
import com.ems.dto.response.AttendanceResponse;
import com.ems.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for attendance management endpoints
 * Handles check-in, check-out, and attendance tracking
 */
@RestController
@RequestMapping("/api/attendance")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AttendanceController {
    
    @Autowired
    private AttendanceService attendanceService;
    
    /**
     * Mark check-in for current employee
     * POST /api/attendance/check-in
     * Requires authentication - any authenticated user can check in
     * 
     * @return Attendance record with check-in time
     * 
     * Response Codes:
     * 201 Created - Checked in successfully
     * 401 Unauthorized - Not authenticated
     * 404 Not Found - Employee profile not found
     * 409 Conflict - Already checked in today
     */
    @PostMapping("/check-in")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkIn() {
        
        // Mark check-in
        AttendanceResponse response = attendanceService.checkIn();
        
        // Return created response
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Checked in successfully", response));
    }
    
    /**
     * Mark check-out for current employee
     * POST /api/attendance/check-out
     * Requires authentication
     * 
     * @return Attendance record with check-out time and working hours
     * 
     * Response Codes:
     * 200 OK - Checked out successfully
     * 400 Bad Request - Not checked in yet or already checked out
     * 401 Unauthorized - Not authenticated
     * 404 Not Found - Employee profile not found
     */
    @PostMapping("/check-out")
    public ResponseEntity<ApiResponse<AttendanceResponse>> checkOut() {
        
        // Mark check-out
        AttendanceResponse response = attendanceService.checkOut();
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Checked out successfully", response)
        );
    }
    
    /**
     * Get attendance records by employee
     * GET /api/attendance/employee/{employeeId}?page=0&size=10&startDate=2024-01-01&endDate=2024-12-31
     * Access control:
     * - ADMIN/HR: can view any employee's attendance
     * - MANAGER: can view department employees' attendance
     * - EMPLOYEE: can view own attendance
     * 
     * Query Parameters:
     * - page: Page number (default: 0)
     * - size: Page size (default: 10)
     * - startDate: Start date filter (optional, ISO format: yyyy-MM-dd)
     * - endDate: End date filter (optional, ISO format: yyyy-MM-dd)
     * 
     * @param employeeId Employee ID
     * @return Page of attendance records
     * 
     * Response Codes:
     * 200 OK - Attendance records retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - Access denied to this employee's attendance
     * 404 Not Found - Employee not found
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<Page<AttendanceResponse>>> getAttendanceByEmployee(
            @PathVariable Long employeeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        // Get attendance records
        Page<AttendanceResponse> response = attendanceService.getAttendanceByEmployee(
                employeeId, page, size, startDate, endDate);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Attendance records retrieved successfully", 
                        response)
        );
    }
    
    /**
     * Get today's attendance for all employees
     * GET /api/attendance/today
     * Requires ADMIN, HR, or MANAGER role
     * Managers see only department attendance
     * 
     * @return List of today's attendance records
     * 
     * Response Codes:
     * 200 OK - Attendance retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     */
    @GetMapping("/today")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getTodayAttendance() {
        
        // Get today's attendance
        List<AttendanceResponse> response = attendanceService.getTodayAttendance();
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Today's attendance retrieved successfully", 
                        response)
        );
    }
    
    /**
     * Update attendance record (manual correction)
     * PUT /api/attendance/{id}
     * Requires ADMIN or HR role
     * Used for correcting attendance errors
     * 
     * @param id Attendance record ID
     * @param request Updated attendance details
     * @return Updated attendance record
     * 
     * Response Codes:
     * 200 OK - Attendance updated successfully
     * 400 Bad Request - Validation errors or invalid time
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     * 404 Not Found - Attendance record not found
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<AttendanceResponse>> updateAttendance(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceRequest request) {
        
        // Update attendance
        AttendanceResponse response = attendanceService.updateAttendance(id, request);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Attendance updated successfully", response)
        );
    }
    
    /**
     * Delete attendance record
     * DELETE /api/attendance/{id}
     * Requires ADMIN role
     * 
     * @param id Attendance record ID
     * @return Success message
     * 
     * Response Codes:
     * 204 No Content - Attendance deleted successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have ADMIN role
     * 404 Not Found - Attendance record not found
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteAttendance(@PathVariable Long id) {
        
        // Delete attendance
        attendanceService.deleteAttendance(id);
        
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(new ApiResponse<>(true, "Attendance deleted successfully", null));
    }
    
    /**
     * Get attendance report for date range
     * GET /api/attendance/report?startDate=2024-01-01&endDate=2024-12-31&departmentId=1
     * Requires ADMIN, HR, or MANAGER role
     * Managers see only department report (unless departmentId specified and they manage it)
     * 
     * Query Parameters:
     * - startDate: Start date (required, ISO format: yyyy-MM-dd)
     * - endDate: End date (required, ISO format: yyyy-MM-dd)
     * - departmentId: Filter by department (optional)
     * 
     * @return List of attendance records
     * 
     * Response Codes:
     * 200 OK - Report generated successfully
     * 400 Bad Request - Invalid date range
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     */
    @GetMapping("/report")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>> getAttendanceReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
                LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) 
                LocalDate endDate,
            @RequestParam(required = false) Long departmentId) {
        
        // Generate attendance report
        List<AttendanceResponse> response = attendanceService.getAttendanceReport(
                startDate, endDate, departmentId);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Attendance report generated successfully", 
                        response)
        );
    }
}