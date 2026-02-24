package com.ems.controller;

import com.ems.dto.request.EmployeeRequest;
import com.ems.dto.response.ApiResponse;
import com.ems.dto.response.EmployeeResponse;
import com.ems.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for employee management endpoints
 * Handles CRUD operations for employees
 */
@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*", maxAge = 3600)
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;
    
    /**
     * Create new employee
     * POST /api/employees
     * Requires ADMIN or HR role
     * 
     * @param request Employee details
     * @return Created employee
     * 
     * Response Codes:
     * 201 Created - Employee created successfully
     * 400 Bad Request - Validation errors or duplicate email/employee ID
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     * 404 Not Found - Department or manager not found
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {
        
        // Create employee
        EmployeeResponse response = employeeService.createEmployee(request);
        
        // Return created response
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Employee created successfully", response));
    }
    
    /**
     * Get all employees with pagination and filters
     * GET /api/employees?page=0&size=10&search=john&departmentId=1
     * Requires ADMIN, HR, or MANAGER role
     * 
     * Query Parameters:
     * - page: Page number (default: 0)
     * - size: Page size (default: 10)
     * - search: Search term for name, email, or employee ID (optional)
     * - departmentId: Filter by department (optional)
     * 
     * @return Page of employees
     * 
     * Response Codes:
     * 200 OK - Employees retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ResponseEntity<ApiResponse<Page<EmployeeResponse>>> getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long departmentId) {
        
        // Get employees with filters
        Page<EmployeeResponse> response = employeeService.getAllEmployees(
                page, size, search, departmentId);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employees retrieved successfully", response)
        );
    }
    
    /**
     * Get employee by ID
     * GET /api/employees/{id}
     * Requires authentication - employees can view their own profile,
     * ADMIN/HR can view all, MANAGER can view department employees
     * 
     * @param id Employee ID
     * @return Employee details
     * 
     * Response Codes:
     * 200 OK - Employee retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - Access denied to this employee
     * 404 Not Found - Employee not found
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER', 'EMPLOYEE')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getEmployeeById(
            @PathVariable Long id) {
        
        // Get employee by ID
        EmployeeResponse response = employeeService.getEmployeeById(id);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee retrieved successfully", response)
        );
    }
    
    /**
     * Update employee
     * PUT /api/employees/{id}
     * Requires ADMIN or HR role
     * 
     * @param id Employee ID
     * @param request Updated employee details
     * @return Updated employee
     * 
     * Response Codes:
     * 200 OK - Employee updated successfully
     * 400 Bad Request - Validation errors or duplicate email/employee ID
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     * 404 Not Found - Employee, department, or manager not found
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<EmployeeResponse>> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {
        
        // Update employee
        EmployeeResponse response = employeeService.updateEmployee(id, request);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employee updated successfully", response)
        );
    }
    
    /**
     * Delete employee (hard delete)
     * DELETE /api/employees/{id}
     * Requires ADMIN role
     * 
     * @param id Employee ID
     * @return Success message
     * 
     * Response Codes:
     * 204 No Content - Employee deleted successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have ADMIN role
     * 404 Not Found - Employee not found
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteEmployee(@PathVariable Long id) {
        
        // Delete employee
        employeeService.deleteEmployee(id);
        
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(new ApiResponse<>(true, "Employee deleted successfully", null));
    }
    
    /**
     * Get employees by department
     * GET /api/employees/department/{departmentId}
     * Requires ADMIN, HR, or MANAGER role
     * 
     * @param departmentId Department ID
     * @return List of employees in department
     * 
     * Response Codes:
     * 200 OK - Employees retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     * 404 Not Found - Department not found
     */
    @GetMapping("/department/{departmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getEmployeesByDepartment(
            @PathVariable Long departmentId) {
        
        // Get employees by department
        List<EmployeeResponse> response = employeeService
                .getEmployeesByDepartment(departmentId);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Employees retrieved successfully", response)
        );
    }
    
    /**
     * Get current logged-in employee profile
     * GET /api/employees/me
     * Requires authentication
     * 
     * @return Current employee details
     * 
     * Response Codes:
     * 200 OK - Profile retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 404 Not Found - Employee profile not found for current user
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<EmployeeResponse>> getCurrentEmployee() {
        
        // Get current employee profile
        EmployeeResponse response = employeeService.getCurrentEmployee();
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Profile retrieved successfully", response)
        );
    }
}