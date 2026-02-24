package com.ems.controller;

import com.ems.dto.request.LeaveRequest;
import com.ems.dto.response.ApiResponse;
import com.ems.dto.response.LeaveBalanceResponse;
import com.ems.dto.response.LeaveResponse;
import com.ems.enums.LeaveStatus;
import com.ems.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for leave management endpoints
 * Handles leave applications, approvals, rejections, and balance tracking
 */
@RestController
@RequestMapping("/api/leaves")
@CrossOrigin(origins = "*", maxAge = 3600)
public class LeaveController {
    
    @Autowired
    private LeaveService leaveService;
    
    /**
     * Apply for leave
     * POST /api/leaves
     * Requires authentication - any authenticated user can apply for leave
     * 
     * @param request Leave application details
     * @return Created leave application
     * 
     * Response Codes:
     * 201 Created - Leave applied successfully
     * 400 Bad Request - Validation errors, insufficient balance, or overlapping dates
     * 401 Unauthorized - Not authenticated
     * 404 Not Found - Employee profile not found
     */
    @PostMapping
    public ResponseEntity<ApiResponse<LeaveResponse>> applyLeave(
            @Valid @RequestBody LeaveRequest request) {
        
        // Apply for leave
        LeaveResponse response = leaveService.applyLeave(request);
        
        // Return created response
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Leave applied successfully", response));
    }
    
    /**
     * Get all leaves with filters and pagination
     * GET /api/leaves?page=0&size=10&status=PENDING&employeeId=1
     * Access control:
     * - ADMIN/HR: see all leaves
     * - MANAGER: see department leaves
     * - EMPLOYEE: see own leaves
     * 
     * Query Parameters:
     * - page: Page number (default: 0)
     * - size: Page size (default: 10)
     * - status: Filter by leave status (optional)
     * - employeeId: Filter by employee (optional)
     * 
     * @return Page of leaves
     * 
     * Response Codes:
     * 200 OK - Leaves retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - Access denied
     */
    @GetMapping
    public ResponseEntity<ApiResponse<Page<LeaveResponse>>> getAllLeaves(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) LeaveStatus status,
            @RequestParam(required = false) Long employeeId) {
        
        // Get leaves with filters
        Page<LeaveResponse> response = leaveService.getAllLeaves(
                page, size, status, employeeId);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Leaves retrieved successfully", response)
        );
    }
    
    /**
     * Get leave by ID
     * GET /api/leaves/{id}
     * Access control:
     * - ADMIN/HR: can view any leave
     * - MANAGER: can view department leaves
     * - EMPLOYEE: can view own leaves
     * 
     * @param id Leave ID
     * @return Leave details
     * 
     * Response Codes:
     * 200 OK - Leave retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - Access denied to this leave
     * 404 Not Found - Leave not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LeaveResponse>> getLeaveById(
            @PathVariable Long id) {
        
        // Get leave by ID
        LeaveResponse response = leaveService.getLeaveById(id);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Leave retrieved successfully", response)
        );
    }
    
    /**
     * Approve leave request
     * PUT /api/leaves/{id}/approve
     * Requires ADMIN, HR, or MANAGER role
     * Managers can only approve leaves for their department
     * 
     * @param id Leave ID
     * @return Approved leave details
     * 
     * Response Codes:
     * 200 OK - Leave approved successfully
     * 400 Bad Request - Leave already processed
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - No permission to approve this leave
     * 404 Not Found - Leave not found
     */
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ResponseEntity<ApiResponse<LeaveResponse>> approveLeave(
            @PathVariable Long id) {
        
        // Approve leave
        LeaveResponse response = leaveService.approveLeave(id);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Leave approved successfully", response)
        );
    }
    
    /**
     * Reject leave request
     * PUT /api/leaves/{id}/reject?reason=Not enough coverage
     * Requires ADMIN, HR, or MANAGER role
     * Managers can only reject leaves for their department
     * 
     * @param id Leave ID
     * @param reason Rejection reason (required)
     * @return Rejected leave details
     * 
     * Response Codes:
     * 200 OK - Leave rejected successfully
     * 400 Bad Request - Leave already processed or missing reason
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - No permission to reject this leave
     * 404 Not Found - Leave not found
     */
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ResponseEntity<ApiResponse<LeaveResponse>> rejectLeave(
            @PathVariable Long id,
            @RequestParam String reason) {
        
        // Reject leave
        LeaveResponse response = leaveService.rejectLeave(id, reason);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Leave rejected successfully", response)
        );
    }
    
    /**
     * Cancel leave request
     * DELETE /api/leaves/{id}
     * Access control:
     * - EMPLOYEE: can cancel own pending/approved leaves
     * - ADMIN: can cancel any leave
     * 
     * @param id Leave ID
     * @return Success message
     * 
     * Response Codes:
     * 204 No Content - Leave cancelled successfully
     * 400 Bad Request - Cannot cancel this leave
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - Can only cancel own leaves
     * 404 Not Found - Leave not found
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancelLeave(@PathVariable Long id) {
        
        // Cancel leave
        leaveService.cancelLeave(id);
        
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(new ApiResponse<>(true, "Leave cancelled successfully", null));
    }
    
    /**
     * Get leaves by employee
     * GET /api/leaves/employee/{employeeId}
     * Access control:
     * - ADMIN/HR: can view any employee's leaves
     * - MANAGER: can view department employees' leaves
     * - EMPLOYEE: can view own leaves
     * 
     * @param employeeId Employee ID
     * @return List of employee's leaves
     * 
     * Response Codes:
     * 200 OK - Leaves retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - Access denied to this employee's leaves
     * 404 Not Found - Employee not found
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getLeavesByEmployee(
            @PathVariable Long employeeId) {
        
        // Get leaves by employee
        List<LeaveResponse> response = leaveService.getLeavesByEmployee(employeeId);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee leaves retrieved successfully", response)
        );
    }
    
    /**
     * Get all pending leave requests
     * GET /api/leaves/pending
     * Requires ADMIN, HR, or MANAGER role
     * Managers see only department pending leaves
     * 
     * @return List of pending leaves
     * 
     * Response Codes:
     * 200 OK - Pending leaves retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     */
    @GetMapping("/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<LeaveResponse>>> getPendingLeaves() {
        
        // Get pending leaves
        List<LeaveResponse> response = leaveService.getPendingLeaves();
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Pending leaves retrieved successfully", response)
        );
    }
    
    /**
     * Get leave balance for employee
     * GET /api/leaves/balance/{employeeId}
     * Access control:
     * - ADMIN/HR: can view any employee's balance
     * - EMPLOYEE: can view own balance
     * 
     * @param employeeId Employee ID
     * @return Leave balance details
     * 
     * Response Codes:
     * 200 OK - Leave balance retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - Access denied to this employee's data
     * 404 Not Found - Employee not found
     */
    @GetMapping("/balance/{employeeId}")
    public ResponseEntity<ApiResponse<LeaveBalanceResponse>> getLeaveBalance(
            @PathVariable Long employeeId) {
        
        // Get leave balance
        LeaveBalanceResponse response = leaveService.getLeaveBalance(employeeId);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Leave balance retrieved successfully", response)
        );
    }
}