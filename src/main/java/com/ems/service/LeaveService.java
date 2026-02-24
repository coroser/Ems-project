package com.ems.service;

import com.ems.dto.request.LeaveRequest;
import com.ems.dto.response.LeaveBalanceResponse;
import com.ems.dto.response.LeaveResponse;
import com.ems.entity.*;
import com.ems.enums.AttendanceStatus;
import com.ems.enums.LeaveStatus;
import com.ems.enums.LeaveType;
import com.ems.enums.RoleType;
import com.ems.exception.BusinessException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for leave management operations
 * Handles leave applications, approvals, rejections, and balance tracking
 */
@Service
@Transactional
public class LeaveService {
    
    @Autowired
    private LeaveRepository leaveRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private AuthService authService;
    
    /**
     * Apply for leave
     * @param request Leave application details
     * @return Created leave response
     */
    public LeaveResponse applyLeave(LeaveRequest request) {
        // Get current employee
        User currentUser = authService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee profile not found for current user"));
        
        // Validate dates
        validateLeaveDates(request.getStartDate(), request.getEndDate());
        
        // Check for overlapping leaves
        List<Leave> overlappingLeaves = leaveRepository.findOverlappingLeaves(
                employee.getId(), request.getStartDate(), request.getEndDate());
        
        if (!overlappingLeaves.isEmpty()) {
            throw new BusinessException(
                    "Leave dates overlap with existing approved leave");
        }
        
        // Calculate number of days
        int numberOfDays = calculateLeaveDays(request.getStartDate(), 
                                              request.getEndDate());
        
        // Check leave balance (skip for unpaid leave)
        if (request.getLeaveType() != LeaveType.UNPAID_LEAVE) {
            checkLeaveBalance(employee, request.getLeaveType(), numberOfDays);
        }
        
        // Create leave entity
        Leave leave = new Leave();
        leave.setEmployee(employee);
        leave.setLeaveType(request.getLeaveType());
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setReason(request.getReason());
        leave.setStatus(LeaveStatus.PENDING);
        
        // Save leave
        Leave savedLeave = leaveRepository.save(leave);
        
        return mapEntityToResponse(savedLeave);
    }
    
    /**
     * Get all leaves with filters and pagination
     * Admin/HR see all, Manager sees department leaves, Employee sees own
     * @param page Page number
     * @param size Page size
     * @param status Leave status filter (optional)
     * @param employeeId Employee ID filter (optional)
     * @return Page of leave responses
     */
    public Page<LeaveResponse> getAllLeaves(int page, int size, 
                                            LeaveStatus status, Long employeeId) {
        // Create pageable with sorting by creation date (newest first)
        Pageable pageable = PageRequest.of(page, size, 
                Sort.by("createdAt").descending());
        
        // Get current user and check role
        User currentUser = authService.getCurrentUser();
        
        // Admin and HR can see all leaves
        if (hasRole(currentUser, RoleType.ROLE_ADMIN) || 
            hasRole(currentUser, RoleType.ROLE_HR)) {
            return leaveRepository.findLeavesWithFilters(employeeId, status, pageable)
                    .map(this::mapEntityToResponse);
        }
        
        // Manager can see department leaves
        if (hasRole(currentUser, RoleType.ROLE_MANAGER)) {
            Employee manager = employeeRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Employee profile not found"));
            
            if (manager.getDepartment() != null) {
                // If specific employee requested, verify they're in manager's department
                if (employeeId != null) {
                    Employee requestedEmployee = employeeRepository.findById(employeeId)
                            .orElseThrow(() -> new ResourceNotFoundException(
                                    "Employee not found"));
                    
                    if (!requestedEmployee.getDepartment().getId()
                            .equals(manager.getDepartment().getId())) {
                        throw new BusinessException(
                                "Access denied: Employee not in your department");
                    }
                }
                
                // Return leaves for manager's department
                List<Leave> departmentLeaves = status != null ?
                        leaveRepository.findByEmployeeDepartmentIdAndStatus(
                                manager.getDepartment().getId(), status) :
                        leaveRepository.findAll().stream()
                                .filter(l -> l.getEmployee().getDepartment() != null &&
                                           l.getEmployee().getDepartment().getId()
                                                   .equals(manager.getDepartment().getId()))
                                .collect(Collectors.toList());
                
                // Manual pagination (could be optimized with custom query)
                int start = (int) pageable.getOffset();
                int end = Math.min(start + pageable.getPageSize(), 
                                  departmentLeaves.size());
                
                List<LeaveResponse> pageContent = departmentLeaves
                        .subList(start, end).stream()
                        .map(this::mapEntityToResponse)
                        .collect(Collectors.toList());
                
                return new org.springframework.data.domain.PageImpl<>(
                        pageContent, pageable, departmentLeaves.size());
            }
        }
        
        // Regular employee can only see their own leaves
        Employee employee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee profile not found"));
        
        return leaveRepository.findLeavesWithFilters(employee.getId(), status, pageable)
                .map(this::mapEntityToResponse);
    }
    
    /**
     * Get leave by ID
     * @param id Leave ID
     * @return Leave response
     */
    public LeaveResponse getLeaveById(Long id) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave not found with id: " + id));
        
        // Check access permissions
        checkLeaveAccess(leave);
        
        return mapEntityToResponse(leave);
    }
    
    /**
     * Approve leave request
     * @param id Leave ID
     * @return Updated leave response
     */
    public LeaveResponse approveLeave(Long id) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave not found with id: " + id));
        
        // Validate leave can be approved
        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException(
                    "Only pending leaves can be approved. Current status: " 
                    + leave.getStatus());
        }
        
        // Check if current user can approve this leave
        checkApprovalPermission(leave);
        
        // Get current user as approver
        User currentUser = authService.getCurrentUser();
        Employee approver = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee profile not found"));
        
        // Update leave status
        leave.setStatus(LeaveStatus.APPROVED);
        leave.setApprovedBy(approver);
        leave.setApprovedDate(LocalDateTime.now());
        
        // Update leave balance (skip for unpaid leave)
        if (leave.getLeaveType() != LeaveType.UNPAID_LEAVE) {
            updateLeaveBalance(leave.getEmployee(), leave.getLeaveType(), 
                             leave.getNumberOfDays(), false);
        }
        
        // Auto-mark attendance as ON_LEAVE for approved dates
        markAttendanceForLeave(leave);
        
        // Save updated leave
        Leave updatedLeave = leaveRepository.save(leave);
        
        return mapEntityToResponse(updatedLeave);
    }
    
    /**
     * Reject leave request
     * @param id Leave ID
     * @param reason Rejection reason
     * @return Updated leave response
     */
    public LeaveResponse rejectLeave(Long id, String reason) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave not found with id: " + id));
        
        // Validate leave can be rejected
        if (leave.getStatus() != LeaveStatus.PENDING) {
            throw new BusinessException(
                    "Only pending leaves can be rejected. Current status: " 
                    + leave.getStatus());
        }
        
        // Validate rejection reason
        if (reason == null || reason.trim().isEmpty()) {
            throw new BusinessException("Rejection reason is required");
        }
        
        // Check if current user can reject this leave
        checkApprovalPermission(leave);
        
        // Get current user as approver
        User currentUser = authService.getCurrentUser();
        Employee approver = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee profile not found"));
        
        // Update leave status
        leave.setStatus(LeaveStatus.REJECTED);
        leave.setApprovedBy(approver);
        leave.setApprovedDate(LocalDateTime.now());
        leave.setRejectionReason(reason);
        
        // Save updated leave
        Leave updatedLeave = leaveRepository.save(leave);
        
        return mapEntityToResponse(updatedLeave);
    }
    
    /**
     * Cancel leave request
     * Employee can cancel their own pending/approved leaves
     * Admin can cancel any leave
     * @param id Leave ID
     */
    public void cancelLeave(Long id) {
        Leave leave = leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave not found with id: " + id));
        
        // Get current user
        User currentUser = authService.getCurrentUser();
        
        // Admin can cancel any leave
        boolean isAdmin = hasRole(currentUser, RoleType.ROLE_ADMIN);
        
        // Employee can only cancel their own leaves
        if (!isAdmin) {
            Employee employee = employeeRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Employee profile not found"));
            
            if (!leave.getEmployee().getId().equals(employee.getId())) {
                throw new BusinessException(
                        "You can only cancel your own leave requests");
            }
        }
        
        // Cannot cancel rejected leaves
        if (leave.getStatus() == LeaveStatus.REJECTED) {
            throw new BusinessException("Cannot cancel rejected leave");
        }
        
        // Cannot cancel already cancelled leaves
        if (leave.getStatus() == LeaveStatus.CANCELLED) {
            throw new BusinessException("Leave is already cancelled");
        }
        
        // Restore leave balance if leave was approved
        if (leave.getStatus() == LeaveStatus.APPROVED && 
            leave.getLeaveType() != LeaveType.UNPAID_LEAVE) {
            updateLeaveBalance(leave.getEmployee(), leave.getLeaveType(), 
                             leave.getNumberOfDays(), true);
        }
        
        // Update leave status
        leave.setStatus(LeaveStatus.CANCELLED);
        leaveRepository.save(leave);
    }
    
    /**
     * Get leaves by employee
     * @param employeeId Employee ID
     * @return List of leave responses
     */
    public List<LeaveResponse> getLeavesByEmployee(Long employeeId) {
        // Verify employee exists
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + employeeId));
        
        // Check access permissions
        User currentUser = authService.getCurrentUser();
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElse(null);
        
        // Employees can only view their own leaves unless admin/HR/manager
        if (currentEmployee != null && 
            !currentEmployee.getId().equals(employeeId) &&
            !hasRole(currentUser, RoleType.ROLE_ADMIN) &&
            !hasRole(currentUser, RoleType.ROLE_HR)) {
            
            // Check if manager of same department
            if (!hasRole(currentUser, RoleType.ROLE_MANAGER) ||
                employee.getDepartment() == null ||
                !employee.getDepartment().equals(currentEmployee.getDepartment())) {
                throw new BusinessException("Access denied to this employee's leaves");
            }
        }
        
        List<Leave> leaves = leaveRepository.findByEmployeeId(employeeId);
        
        return leaves.stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all pending leave requests
     * For managers to review
     * @return List of pending leave responses
     */
    public List<LeaveResponse> getPendingLeaves() {
        User currentUser = authService.getCurrentUser();
        
        // Admin and HR see all pending leaves
        if (hasRole(currentUser, RoleType.ROLE_ADMIN) || 
            hasRole(currentUser, RoleType.ROLE_HR)) {
            List<Leave> pendingLeaves = leaveRepository
                    .findByStatusOrderByCreatedAtAsc(LeaveStatus.PENDING);
            
            return pendingLeaves.stream()
                    .map(this::mapEntityToResponse)
                    .collect(Collectors.toList());
        }
        
        // Manager sees department pending leaves
        if (hasRole(currentUser, RoleType.ROLE_MANAGER)) {
            Employee manager = employeeRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Employee profile not found"));
            
            if (manager.getDepartment() != null) {
                List<Leave> departmentPendingLeaves = leaveRepository
                        .findByEmployeeDepartmentIdAndStatus(
                                manager.getDepartment().getId(), 
                                LeaveStatus.PENDING);
                
                return departmentPendingLeaves.stream()
                        .map(this::mapEntityToResponse)
                        .collect(Collectors.toList());
            }
        }
        
        throw new BusinessException(
                "Only managers, HR, and admins can view pending leaves");
    }
    
    /**
     * Get leave balance for employee
     * @param employeeId Employee ID
     * @return Leave balance response
     */
    public LeaveBalanceResponse getLeaveBalance(Long employeeId) {
        // Verify employee exists
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + employeeId));
        
        // Check access permissions
        checkEmployeeDataAccess(employeeId);
        
        // Get or create leave balance
        LeaveBalance leaveBalance = leaveBalanceRepository
                .findByEmployeeId(employeeId)
                .orElseGet(() -> {
                    // Create new leave balance if doesn't exist
                    LeaveBalance newBalance = new LeaveBalance();
                    newBalance.setEmployee(employee);
                    newBalance.setYear(LocalDateTime.now().getYear());
                    return leaveBalanceRepository.save(newBalance);
                });
        
        return mapLeaveBalanceToResponse(leaveBalance);
    }
    
    /**
     * Validate leave dates
     * Start date must be before or equal to end date
     * Start date cannot be in the past
     */
    private void validateLeaveDates(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new BusinessException(
                    "Start date must be before or equal to end date");
        }
        
        // Allow same day and future leaves only
        if (startDate.isBefore(LocalDate.now())) {
            throw new BusinessException("Cannot apply for past dates");
        }
    }
    
    /**
     * Calculate number of leave days (inclusive)
     */
    private int calculateLeaveDays(LocalDate startDate, LocalDate endDate) {
        return (int) java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
    }
    
    /**
     * Check if employee has sufficient leave balance
     */
    private void checkLeaveBalance(Employee employee, LeaveType leaveType, 
                                   int requestedDays) {
        LeaveBalance leaveBalance = leaveBalanceRepository
                .findByEmployeeId(employee.getId())
                .orElseThrow(() -> new BusinessException(
                        "Leave balance not found for employee"));
        
        if (!leaveBalance.hasSufficientBalance(leaveType, requestedDays)) {
            throw new BusinessException(
                    "Insufficient " + leaveType + " balance. Requested: " 
                    + requestedDays + " days");
        }
    }
    
    /**
     * Update leave balance when leave is approved or cancelled
     * @param employee Employee
     * @param leaveType Type of leave
     * @param days Number of days
     * @param restore true to restore balance (cancel), false to deduct (approve)
     */
    private void updateLeaveBalance(Employee employee, LeaveType leaveType, 
                                    int days, boolean restore) {
        LeaveBalance leaveBalance = leaveBalanceRepository
                .findByEmployeeId(employee.getId())
                .orElseThrow(() -> new BusinessException(
                        "Leave balance not found for employee"));
        
        if (restore) {
            leaveBalance.restoreLeave(leaveType, days);
        } else {
            leaveBalance.deductLeave(leaveType, days);
        }
        
        leaveBalanceRepository.save(leaveBalance);
    }
    
    /**
     * Mark attendance as ON_LEAVE for approved leave dates
     */
    private void markAttendanceForLeave(Leave leave) {
        LocalDate currentDate = leave.getStartDate();
        
        while (!currentDate.isAfter(leave.getEndDate())) {
            // Check if attendance already exists for this date
            if (!attendanceRepository.existsByEmployeeIdAndDate(
                    leave.getEmployee().getId(), currentDate)) {
                
                // Create attendance record as ON_LEAVE
                Attendance attendance = new Attendance();
                attendance.setEmployee(leave.getEmployee());
                attendance.setDate(currentDate);
                attendance.setStatus(AttendanceStatus.ON_LEAVE);
                attendance.setRemarks("Auto-marked for approved leave: " 
                        + leave.getLeaveType());
                
                attendanceRepository.save(attendance);
            }
            
            currentDate = currentDate.plusDays(1);
        }
    }
    
    /**
     * Check if current user can approve/reject the leave
     * Managers can only approve leaves for their department
     */
    private void checkApprovalPermission(Leave leave) {
        User currentUser = authService.getCurrentUser();
        
        // Admin and HR can approve any leave
        if (hasRole(currentUser, RoleType.ROLE_ADMIN) || 
            hasRole(currentUser, RoleType.ROLE_HR)) {
            return;
        }
        
        // Manager can only approve leaves for their department
        if (hasRole(currentUser, RoleType.ROLE_MANAGER)) {
            Employee manager = employeeRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Employee profile not found"));
            
            if (manager.getDepartment() != null &&
                leave.getEmployee().getDepartment() != null &&
                manager.getDepartment().getId()
                        .equals(leave.getEmployee().getDepartment().getId())) {
                return;
            }
        }
        
        throw new BusinessException(
                "You don't have permission to approve/reject this leave");
    }
    
    /**
     * Check if current user can access the leave
     */
    private void checkLeaveAccess(Leave leave) {
        User currentUser = authService.getCurrentUser();
        
        // Admin and HR can access any leave
        if (hasRole(currentUser, RoleType.ROLE_ADMIN) || 
            hasRole(currentUser, RoleType.ROLE_HR)) {
            return;
        }
        
        // Employee can access their own leave
        Employee employee = employeeRepository.findByUserId(currentUser.getId())
                .orElse(null);
        
        if (employee != null && 
            leave.getEmployee().getId().equals(employee.getId())) {
            return;
        }
        
        // Manager can access department leaves
        if (employee != null && hasRole(currentUser, RoleType.ROLE_MANAGER) &&
            employee.getDepartment() != null &&
            leave.getEmployee().getDepartment() != null &&
            employee.getDepartment().getId()
                    .equals(leave.getEmployee().getDepartment().getId())) {
            return;
        }
        
        throw new BusinessException("Access denied to this leave request");
    }
    
    /**
     * Check if current user can access employee data
     */
    private void checkEmployeeDataAccess(Long employeeId) {
        User currentUser = authService.getCurrentUser();
        
        // Admin and HR can access any employee data
        if (hasRole(currentUser, RoleType.ROLE_ADMIN) || 
            hasRole(currentUser, RoleType.ROLE_HR)) {
            return;
        }
        
        // Employee can access their own data
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElse(null);
        
        if (currentEmployee != null && 
            currentEmployee.getId().equals(employeeId)) {
            return;
        }
        
        throw new BusinessException("Access denied to this employee's data");
    }
    
    /**
     * Check if user has specific role
     */
    private boolean hasRole(User user, RoleType roleType) {
        return user.getRoles().stream()
                .anyMatch(role -> role.getName() == roleType);
    }
    
    /**
     * Map entity to response DTO
     */
    private LeaveResponse mapEntityToResponse(Leave leave) {
        LeaveResponse response = new LeaveResponse();
        response.setId(leave.getId());
        response.setEmployeeId(leave.getEmployee().getId());
        response.setEmployeeName(leave.getEmployee().getFullName());
        response.setLeaveType(leave.getLeaveType());
        response.setStartDate(leave.getStartDate());
        response.setEndDate(leave.getEndDate());
        response.setNumberOfDays(leave.getNumberOfDays());
        response.setReason(leave.getReason());
        response.setStatus(leave.getStatus());
        response.setCreatedAt(leave.getCreatedAt());
        
        if (leave.getApprovedBy() != null) {
            response.setApprovedByName(leave.getApprovedBy().getFullName());
        }
        
        response.setApprovedDate(leave.getApprovedDate());
        response.setRejectionReason(leave.getRejectionReason());
        
        return response;
    }
    
    /**
     * Map leave balance entity to response DTO
     */
    private LeaveBalanceResponse mapLeaveBalanceToResponse(LeaveBalance leaveBalance) {
        LeaveBalanceResponse response = new LeaveBalanceResponse();
        response.setEmployeeId(leaveBalance.getEmployee().getId());
        response.setEmployeeName(leaveBalance.getEmployee().getFullName());
        response.setTotalAnnualLeave(leaveBalance.getTotalAnnualLeave());
        response.setUsedAnnualLeave(leaveBalance.getUsedAnnualLeave());
        response.setRemainingAnnualLeave(leaveBalance.getRemainingAnnualLeave());
        response.setTotalSickLeave(leaveBalance.getTotalSickLeave());
        response.setUsedSickLeave(leaveBalance.getUsedSickLeave());
        response.setRemainingSickLeave(leaveBalance.getRemainingSickLeave());
        response.setTotalCasualLeave(leaveBalance.getTotalCasualLeave());
        response.setUsedCasualLeave(leaveBalance.getUsedCasualLeave());
        response.setRemainingCasualLeave(leaveBalance.getRemainingCasualLeave());
        response.setYear(leaveBalance.getYear());
        
        return response;
    }
}