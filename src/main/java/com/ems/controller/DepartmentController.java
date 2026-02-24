package com.ems.controller;

import com.ems.dto.request.DepartmentRequest;
import com.ems.dto.response.ApiResponse;
import com.ems.dto.response.DepartmentResponse;
import com.ems.dto.response.EmployeeResponse;
import com.ems.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller for department management endpoints
 * Handles CRUD operations for departments
 */
@RestController
@RequestMapping("/api/departments")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DepartmentController {
    
    @Autowired
    private DepartmentService departmentService;
    
    /**
     * Create new department
     * POST /api/departments
     * Requires ADMIN or HR role
     * 
     * @param request Department details
     * @return Created department
     * 
     * Response Codes:
     * 201 Created - Department created successfully
     * 400 Bad Request - Validation errors or duplicate code/name
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     * 404 Not Found - Manager not found
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<DepartmentResponse>> createDepartment(
            @Valid @RequestBody DepartmentRequest request) {
        
        // Create department
        DepartmentResponse response = departmentService.createDepartment(request);
        
        // Return created response
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(true, "Department created successfully", response));
    }
    
    /**
     * Get all departments
     * GET /api/departments
     * Requires authentication - all authenticated users can view departments
     * 
     * @return List of all departments
     * 
     * Response Codes:
     * 200 OK - Departments retrieved successfully
     * 401 Unauthorized - Not authenticated
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<DepartmentResponse>>> getAllDepartments() {
        
        // Get all departments
        List<DepartmentResponse> response = departmentService.getAllDepartments();
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Departments retrieved successfully", response)
        );
    }
    
    /**
     * Get department by ID
     * GET /api/departments/{id}
     * Requires authentication
     * 
     * @param id Department ID
     * @return Department details
     * 
     * Response Codes:
     * 200 OK - Department retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 404 Not Found - Department not found
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DepartmentResponse>> getDepartmentById(
            @PathVariable Long id) {
        
        // Get department by ID
        DepartmentResponse response = departmentService.getDepartmentById(id);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Department retrieved successfully", response)
        );
    }
    
    /**
     * Update department
     * PUT /api/departments/{id}
     * Requires ADMIN or HR role
     * 
     * @param id Department ID
     * @param request Updated department details
     * @return Updated department
     * 
     * Response Codes:
     * 200 OK - Department updated successfully
     * 400 Bad Request - Validation errors or duplicate code/name
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     * 404 Not Found - Department or manager not found
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    public ResponseEntity<ApiResponse<DepartmentResponse>> updateDepartment(
            @PathVariable Long id,
            @Valid @RequestBody DepartmentRequest request) {
        
        // Update department
        DepartmentResponse response = departmentService.updateDepartment(id, request);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Department updated successfully", response)
        );
    }
    
    /**
     * Delete department
     * DELETE /api/departments/{id}
     * Requires ADMIN role
     * Cannot delete if department has employees
     * 
     * @param id Department ID
     * @return Success message
     * 
     * Response Codes:
     * 204 No Content - Department deleted successfully
     * 400 Bad Request - Department has employees
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have ADMIN role
     * 404 Not Found - Department not found
     * 409 Conflict - Department has employees
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDepartment(@PathVariable Long id) {
        
        // Delete department
        departmentService.deleteDepartment(id);
        
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(new ApiResponse<>(true, "Department deleted successfully", null));
    }
    
    /**
     * Get all employees in a department
     * GET /api/departments/{id}/employees
     * Requires ADMIN, HR, or MANAGER role
     * 
     * @param id Department ID
     * @return List of employees in department
     * 
     * Response Codes:
     * 200 OK - Employees retrieved successfully
     * 401 Unauthorized - Not authenticated
     * 403 Forbidden - User doesn't have required role
     * 404 Not Found - Department not found
     */
    @GetMapping("/{id}/employees")
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    public ResponseEntity<ApiResponse<List<EmployeeResponse>>> getDepartmentEmployees(
            @PathVariable Long id) {
        
        // Get department employees
        List<EmployeeResponse> response = departmentService.getDepartmentEmployees(id);
        
        return ResponseEntity.ok(
                new ApiResponse<>(true, "Department employees retrieved successfully", 
                        response)
        );
    }
}