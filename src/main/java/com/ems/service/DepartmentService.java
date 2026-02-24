package com.ems.service;

import com.ems.dto.request.DepartmentRequest;
import com.ems.dto.response.DepartmentResponse;
import com.ems.dto.response.EmployeeResponse;
import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.exception.BusinessException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for department management operations
 * Handles CRUD operations for departments
 */
@Service
@Transactional
public class DepartmentService {
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    /**
     * Create new department
     * @param request Department details
     * @return Created department response
     */
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        // Validate department code uniqueness
        if (departmentRepository.existsByDepartmentCode(request.getDepartmentCode())) {
            throw new BusinessException("Department code already exists: " 
                    + request.getDepartmentCode());
        }
        
        // Validate department name uniqueness
        if (departmentRepository.existsByDepartmentName(request.getDepartmentName())) {
            throw new BusinessException("Department name already exists: " 
                    + request.getDepartmentName());
        }
        
        // Create department entity
        Department department = new Department();
        mapRequestToEntity(request, department);
        
        // Save department
        Department savedDepartment = departmentRepository.save(department);
        
        return mapEntityToResponse(savedDepartment);
    }
    
    /**
     * Get all departments
     * @return List of department responses
     */
    public List<DepartmentResponse> getAllDepartments() {
        List<Department> departments = departmentRepository.findAll();
        
        return departments.stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get department by ID
     * @param id Department ID
     * @return Department response
     */
    public DepartmentResponse getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + id));
        
        return mapEntityToResponse(department);
    }
    
    /**
     * Update department
     * @param id Department ID
     * @param request Updated department details
     * @return Updated department response
     */
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        // Find existing department
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + id));
        
        // Validate department code uniqueness (if changed)
        if (!department.getDepartmentCode().equals(request.getDepartmentCode()) && 
            departmentRepository.existsByDepartmentCode(request.getDepartmentCode())) {
            throw new BusinessException("Department code already exists: " 
                    + request.getDepartmentCode());
        }
        
        // Validate department name uniqueness (if changed)
        if (!department.getDepartmentName().equals(request.getDepartmentName()) && 
            departmentRepository.existsByDepartmentName(request.getDepartmentName())) {
            throw new BusinessException("Department name already exists: " 
                    + request.getDepartmentName());
        }
        
        // Update department fields
        mapRequestToEntity(request, department);
        
        // Save updated department
        Department updatedDepartment = departmentRepository.save(department);
        
        return mapEntityToResponse(updatedDepartment);
    }
    
    /**
     * Delete department
     * Cannot delete if department has employees
     * @param id Department ID
     */
    public void deleteDepartment(Long id) {
        // Find department
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + id));
        
        // Check if department has employees
        List<Employee> employees = employeeRepository.findByDepartmentId(id);
        if (!employees.isEmpty()) {
            throw new BusinessException(
                    "Cannot delete department. It has " + employees.size() + 
                    " employee(s). Please reassign or remove employees first.");
        }
        
        // Delete department
        departmentRepository.delete(department);
    }
    
    /**
     * Get all employees in a department
     * @param id Department ID
     * @return List of employee responses
     */
    public List<EmployeeResponse> getDepartmentEmployees(Long id) {
        // Verify department exists
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + id));
        
        // Get employees in department
        List<Employee> employees = employeeRepository.findByDepartmentId(id);
        
        return employees.stream()
                .map(this::mapEmployeeToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Map request DTO to entity
     * Helper method to populate department entity from request
     */
    private void mapRequestToEntity(DepartmentRequest request, Department department) {
        department.setDepartmentCode(request.getDepartmentCode());
        department.setDepartmentName(request.getDepartmentName());
        department.setDescription(request.getDescription());
        department.setLocation(request.getLocation());
        
        // Set manager (optional)
        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Manager not found with id: " + request.getManagerId()));
            department.setManager(manager);
        } else {
            department.setManager(null);
        }
    }
    
    /**
     * Map entity to response DTO
     * Helper method to convert department entity to response
     */
    private DepartmentResponse mapEntityToResponse(Department department) {
        DepartmentResponse response = new DepartmentResponse();
        response.setId(department.getId());
        response.setDepartmentCode(department.getDepartmentCode());
        response.setDepartmentName(department.getDepartmentName());
        response.setDescription(department.getDescription());
        response.setLocation(department.getLocation());
        response.setCreatedAt(department.getCreatedAt());
        
        // Set manager info
        if (department.getManager() != null) {
            response.setManagerId(department.getManager().getId());
            response.setManagerName(department.getManager().getFullName());
        }
        
        // Set employee count
        response.setTotalEmployees(department.getEmployeeCount());
        
        return response;
    }
    
    /**
     * Map employee entity to response DTO
     * Simplified mapping for department employee list
     */
    private EmployeeResponse mapEmployeeToResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setEmployeeId(employee.getEmployeeId());
        response.setFirstName(employee.getFirstName());
        response.setLastName(employee.getLastName());
        response.setEmail(employee.getEmail());
        response.setDesignation(employee.getDesignation());
        
        return response;
    }
}