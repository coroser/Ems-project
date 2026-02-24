package com.ems.service;

import com.ems.dto.request.AttendanceRequest;
import com.ems.dto.response.AttendanceResponse;
import com.ems.entity.Attendance;
import com.ems.entity.Employee;
import com.ems.entity.User;
import com.ems.enums.AttendanceStatus;
import com.ems.enums.RoleType;
import com.ems.exception.BusinessException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.AttendanceRepository;
import com.ems.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for attendance management operations
 * Handles check-in, check-out, and attendance tracking
 */
@Service
@Transactional
public class AttendanceService {
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private AuthService authService;
    
    /**
     * Mark check-in for current employee
     * @return Attendance response
     */
    public AttendanceResponse checkIn() {
        // Get current employee
        User currentUser = authService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee profile not found for current user"));
        
        LocalDate today = LocalDate.now();
        
        // Check if already checked in today
        if (attendanceRepository.existsByEmployeeIdAndDate(employee.getId(), today)) {
            throw new BusinessException("Attendance already marked for today");
        }
        
        // Create attendance record
        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setDate(today);
        attendance.setCheckInTime(LocalTime.now());
        attendance.setStatus(AttendanceStatus.PRESENT);
        
        // Save attendance
        Attendance savedAttendance = attendanceRepository.save(attendance);
        
        return mapEntityToResponse(savedAttendance);
    }
    
    /**
     * Mark check-out for current employee
     * @return Attendance response
     */
    public AttendanceResponse checkOut() {
        // Get current employee
        User currentUser = authService.getCurrentUser();
        Employee employee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee profile not found for current user"));
        
        LocalDate today = LocalDate.now();
        
        // Find today's attendance record
        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndDate(employee.getId(), today)
                .orElseThrow(() -> new BusinessException(
                        "No check-in record found for today. Please check in first."));
        
        // Check if already checked out
        if (attendance.getCheckOutTime() != null) {
            throw new BusinessException("Already checked out for today");
        }
        
        // Update check-out time
        attendance.setCheckOutTime(LocalTime.now());
        
        // Working minutes will be calculated automatically by @PreUpdate
        
        // Save updated attendance
        Attendance updatedAttendance = attendanceRepository.save(attendance);
        
        return mapEntityToResponse(updatedAttendance);
    }
    
    /**
     * Get attendance records by employee with pagination
     * @param employeeId Employee ID
     * @param page Page number
     * @param size Page size
     * @param startDate Start date filter (optional)
     * @param endDate End date filter (optional)
     * @return Page of attendance responses
     */
    public Page<AttendanceResponse> getAttendanceByEmployee(Long employeeId, 
                                                            int page, int size,
                                                            LocalDate startDate, 
                                                            LocalDate endDate) {
        // Verify employee exists
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + employeeId));
        
        // Check access permissions
        checkAttendanceAccess(employeeId);
        
        // Create pageable with sorting by date (newest first)
        Pageable pageable = PageRequest.of(page, size, 
                Sort.by("date").descending());
        
        Page<Attendance> attendances;
        
        if (startDate != null && endDate != null) {
            // Get attendance within date range
            attendances = attendanceRepository.findByEmployeeIdAndDateBetween(
                    employeeId, startDate, endDate, pageable);
        } else {
            // Get all attendance records
            attendances = attendanceRepository.findByEmployeeIdAndDateBetween(
                    employeeId, 
                    LocalDate.now().minusMonths(3), // Default: last 3 months
                    LocalDate.now(), 
                    pageable);
        }
        
        return attendances.map(this::mapEntityToResponse);
    }
    
    /**
     * Get today's attendance for all employees
     * For admin/HR/manager to monitor daily attendance
     * @return List of attendance responses
     */
    public List<AttendanceResponse> getTodayAttendance() {
        // Verify user has permission
        User currentUser = authService.getCurrentUser();
        
        if (!hasRole(currentUser, RoleType.ROLE_ADMIN) &&
            !hasRole(currentUser, RoleType.ROLE_HR) &&
            !hasRole(currentUser, RoleType.ROLE_MANAGER)) {
            throw new BusinessException(
                    "Only admins, HR, and managers can view today's attendance");
        }
        
        LocalDate today = LocalDate.now();
        List<Attendance> attendances = attendanceRepository.findByDate(today);
        
        // If manager, filter by department
        if (hasRole(currentUser, RoleType.ROLE_MANAGER) &&
            !hasRole(currentUser, RoleType.ROLE_ADMIN) &&
            !hasRole(currentUser, RoleType.ROLE_HR)) {
            
            Employee manager = employeeRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Employee profile not found"));
            
            if (manager.getDepartment() != null) {
                attendances = attendances.stream()
                        .filter(a -> a.getEmployee().getDepartment() != null &&
                                   a.getEmployee().getDepartment().getId()
                                           .equals(manager.getDepartment().getId()))
                        .collect(Collectors.toList());
            }
        }
        
        return attendances.stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Update attendance record (manual correction by admin/HR)
     * @param id Attendance ID
     * @param request Updated attendance details
     * @return Updated attendance response
     */
    public AttendanceResponse updateAttendance(Long id, AttendanceRequest request) {
        // Find attendance record
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendance record not found with id: " + id));
        
        // Update fields if provided
        if (request.getDate() != null) {
            // Cannot change to future date
            if (request.getDate().isAfter(LocalDate.now())) {
                throw new BusinessException("Cannot set attendance for future dates");
            }
            attendance.setDate(request.getDate());
        }
        
        if (request.getCheckInTime() != null) {
            attendance.setCheckInTime(request.getCheckInTime());
        }
        
        if (request.getCheckOutTime() != null) {
            // Validate check-out is after check-in
            if (attendance.getCheckInTime() != null &&
                request.getCheckOutTime().isBefore(attendance.getCheckInTime())) {
                throw new BusinessException(
                        "Check-out time must be after check-in time");
            }
            attendance.setCheckOutTime(request.getCheckOutTime());
        }
        
        if (request.getStatus() != null) {
            attendance.setStatus(request.getStatus());
        }
        
        if (request.getRemarks() != null) {
            attendance.setRemarks(request.getRemarks());
        }
        
        // Save updated attendance
        Attendance updatedAttendance = attendanceRepository.save(attendance);
        
        return mapEntityToResponse(updatedAttendance);
    }
    
    /**
     * Delete attendance record
     * @param id Attendance ID
     */
    public void deleteAttendance(Long id) {
        // Find attendance record
        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendance record not found with id: " + id));
        
        // Delete attendance
        attendanceRepository.delete(attendance);
    }
    
    /**
     * Get attendance report for date range
     * @param startDate Start date
     * @param endDate End date
     * @param departmentId Department filter (optional)
     * @return List of attendance responses
     */
    public List<AttendanceResponse> getAttendanceReport(LocalDate startDate, 
                                                        LocalDate endDate,
                                                        Long departmentId) {
        // Validate dates
        if (startDate.isAfter(endDate)) {
            throw new BusinessException("Start date must be before or equal to end date");
        }
        
        // Verify user has permission
        User currentUser = authService.getCurrentUser();
        
        if (!hasRole(currentUser, RoleType.ROLE_ADMIN) &&
            !hasRole(currentUser, RoleType.ROLE_HR) &&
            !hasRole(currentUser, RoleType.ROLE_MANAGER)) {
            throw new BusinessException(
                    "Only admins, HR, and managers can generate attendance reports");
        }
        
        // Get attendance records
        List<Attendance> attendances = attendanceRepository
                .findAttendanceReport(startDate, endDate, departmentId);
        
        // If manager and no department specified, filter by their department
        if (hasRole(currentUser, RoleType.ROLE_MANAGER) &&
            !hasRole(currentUser, RoleType.ROLE_ADMIN) &&
            !hasRole(currentUser, RoleType.ROLE_HR) &&
            departmentId == null) {
            
            Employee manager = employeeRepository.findByUserId(currentUser.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Employee profile not found"));
            
            if (manager.getDepartment() != null) {
                Long managerDeptId = manager.getDepartment().getId();
                attendances = attendances.stream()
                        .filter(a -> a.getEmployee().getDepartment() != null &&
                                   a.getEmployee().getDepartment().getId()
                                           .equals(managerDeptId))
                        .collect(Collectors.toList());
            }
        }
        
        return attendances.stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Check if current user can access attendance data
     */
    private void checkAttendanceAccess(Long employeeId) {
        User currentUser = authService.getCurrentUser();
        
        // Admin and HR can access any attendance
        if (hasRole(currentUser, RoleType.ROLE_ADMIN) || 
            hasRole(currentUser, RoleType.ROLE_HR)) {
            return;
        }
        
        // Employee can access their own attendance
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElse(null);
        
        if (currentEmployee != null && 
            currentEmployee.getId().equals(employeeId)) {
            return;
        }
        
        // Manager can access department attendance
        if (currentEmployee != null && hasRole(currentUser, RoleType.ROLE_MANAGER)) {
            Employee requestedEmployee = employeeRepository.findById(employeeId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Employee not found"));
            
            if (currentEmployee.getDepartment() != null &&
                requestedEmployee.getDepartment() != null &&
                currentEmployee.getDepartment().getId()
                        .equals(requestedEmployee.getDepartment().getId())) {
                return;
            }
        }
        
        throw new BusinessException("Access denied to this attendance data");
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
    private AttendanceResponse mapEntityToResponse(Attendance attendance) {
        AttendanceResponse response = new AttendanceResponse();
        response.setId(attendance.getId());
        response.setEmployeeId(attendance.getEmployee().getId());
        response.setEmployeeName(attendance.getEmployee().getFullName());
        response.setDate(attendance.getDate());
        response.setCheckInTime(attendance.getCheckInTime());
        response.setCheckOutTime(attendance.getCheckOutTime());
        response.setStatus(attendance.getStatus());
        response.setWorkingMinutes(attendance.getWorkingMinutes());
        response.setWorkingHours(attendance.getFormattedWorkingHours());
        response.setRemarks(attendance.getRemarks());
        
        return response;
    }
}