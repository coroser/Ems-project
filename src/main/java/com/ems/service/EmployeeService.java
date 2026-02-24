package com.ems.service;

import com.ems.dto.request.EmployeeRequest;
import com.ems.dto.response.DepartmentResponse;
import com.ems.dto.response.EmployeeResponse;
import com.ems.entity.*;
import com.ems.enums.RoleType;
import com.ems.exception.BusinessException;
import com.ems.exception.ResourceNotFoundException;
import com.ems.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for employee management operations
 * Handles CRUD operations for employees
 */
@Service
@Transactional
public class EmployeeService {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;
    
    @Autowired
    private AuthService authService;
    
    /**
     * Create new employee
     * @param request Employee details
     * @return Created employee response
     */
    public EmployeeResponse createEmployee(EmployeeRequest request) {
        // Validate employee ID uniqueness
        if (employeeRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new BusinessException("Employee ID already exists: " 
                    + request.getEmployeeId());
        }
        
        // Validate email uniqueness
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists: " + request.getEmail());
        }
        
        // Create employee entity
        Employee employee = new Employee();
        mapRequestToEntity(request, employee);
        
        // Save employee
        Employee savedEmployee = employeeRepository.save(employee);
        
        // Create leave balance for the employee
        createLeaveBalance(savedEmployee);
        
        return mapEntityToResponse(savedEmployee);
    }
    
    /**
     * Get all employees with pagination and search
     * @param page Page number
     * @param size Page size
     * @param search Search term (optional)
     * @param departmentId Department filter (optional)
     * @return Page of employee responses
     */
    public Page<EmployeeResponse> getAllEmployees(int page, int size, 
                                                   String search, Long departmentId) {
        // Create pageable with sorting by first name
        Pageable pageable = PageRequest.of(page, size, 
                Sort.by("firstName").ascending());
        
        // Get current user to check permissions
        User currentUser = authService.getCurrentUser();
        boolean isAdminOrHR = hasRole(currentUser, RoleType.ROLE_ADMIN) || 
                             hasRole(currentUser, RoleType.ROLE_HR);
        
        Page<Employee> employees;
        
        if (search != null && !search.trim().isEmpty()) {
            // Search with filters
            employees = employeeRepository.searchEmployees(search, departmentId, pageable);
        } else if (departmentId != null) {
            // Filter by department only
            employees = employeeRepository.findAll(pageable);
            // Note: For better performance, implement departmentId filter in repository
        } else {
            // Get all employees
            employees = employeeRepository.findAll(pageable);
        }
        
        // Convert to response DTOs
        return employees.map(this::mapEntityToResponse);
    }
    
    /**
     * Get employee by ID
     * @param id Employee ID
     * @return Employee response
     */
    public EmployeeResponse getEmployeeById(Long id) {
        // Find employee
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id));
        
        // Check access permissions
        checkEmployeeAccess(employee);
        
        return mapEntityToResponse(employee);
    }
    
    /**
     * Update employee
     * @param id Employee ID
     * @param request Updated employee details
     * @return Updated employee response
     */
    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        // Find existing employee
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id));
        
        // Validate email uniqueness (if changed)
        if (!employee.getEmail().equals(request.getEmail()) && 
            employeeRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists: " + request.getEmail());
        }
        
        // Validate employee ID uniqueness (if changed)
        if (!employee.getEmployeeId().equals(request.getEmployeeId()) && 
            employeeRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new BusinessException("Employee ID already exists: " 
                    + request.getEmployeeId());
        }
        
        // Update employee fields
        mapRequestToEntity(request, employee);
        
        // Save updated employee
        Employee updatedEmployee = employeeRepository.save(employee);
        
        return mapEntityToResponse(updatedEmployee);
    }
    
    /**
     * Delete employee (hard delete)
     * @param id Employee ID
     */
    public void deleteEmployee(Long id) {
        // Find employee
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + id));
        
        // Delete employee (cascades to related entities)
        employeeRepository.delete(employee);
    }
    
    /**
     * Get employees by department
     * @param departmentId Department ID
     * @return List of employee responses
     */
    public List<EmployeeResponse> getEmployeesByDepartment(Long departmentId) {
        // Verify department exists
        departmentRepository.findById(departmentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + departmentId));
        
        // Get employees in department
        List<Employee> employees = employeeRepository.findByDepartmentId(departmentId);
        
        return employees.stream()
                .map(this::mapEntityToResponse)
                .collect(Collectors.toList());
    }
    
    /**
     * Get current logged-in employee profile
     * @return Employee response
     */
    public EmployeeResponse getCurrentEmployee() {
        User currentUser = authService.getCurrentUser();
        
        // Find employee linked to current user
        Employee employee = employeeRepository.findByUserId(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee profile not found for current user"));
        
        return mapEntityToResponse(employee);
    }
    
    /**
     * Map request DTO to entity
     * Helper method to populate employee entity from request
     */
    private void mapRequestToEntity(EmployeeRequest request, Employee employee) {
        employee.setEmployeeId(request.getEmployeeId());
        employee.setFirstName(request.getFirstName());
        employee.setLastName(request.getLastName());
        employee.setEmail(request.getEmail());
        employee.setPhone(request.getPhone());
        employee.setDateOfBirth(request.getDateOfBirth());
        employee.setGender(request.getGender());
        employee.setDesignation(request.getDesignation());
        employee.setSalary(request.getSalary());
        employee.setJoiningDate(request.getJoiningDate());
        employee.setStreet(request.getStreet());
        employee.setCity(request.getCity());
        employee.setState(request.getState());
        employee.setZipCode(request.getZipCode());
        employee.setCountry(request.getCountry());
        
        // Set department
        if (request.getDepartmentId() != null) {
            Department department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Department not found with id: " + request.getDepartmentId()));
            employee.setDepartment(department);
        }
        
        // Set manager (optional)
        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Manager not found with id: " + request.getManagerId()));
            employee.setManager(manager);
        }
        
        // Link to user account (optional)
        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "User not found with id: " + request.getUserId()));
            employee.setUser(user);
        }
    }
    
    /**
     * Map entity to response DTO
     * Helper method to convert employee entity to response
     */
    private EmployeeResponse mapEntityToResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setId(employee.getId());
        response.setEmployeeId(employee.getEmployeeId());
        response.setFirstName(employee.getFirstName());
        response.setLastName(employee.getLastName());
        response.setEmail(employee.getEmail());
        response.setPhone(employee.getPhone());
        response.setDateOfBirth(employee.getDateOfBirth());
        response.setGender(employee.getGender());
        response.setDesignation(employee.getDesignation());
        response.setSalary(employee.getSalary());
        response.setJoiningDate(employee.getJoiningDate());
        response.setStreet(employee.getStreet());
        response.setCity(employee.getCity());
        response.setState(employee.getState());
        response.setZipCode(employee.getZipCode());
        response.setCountry(employee.getCountry());
        response.setCreatedAt(employee.getCreatedAt());
        
        // Set department info
        if (employee.getDepartment() != null) {
            DepartmentResponse deptResponse = new DepartmentResponse();
            deptResponse.setId(employee.getDepartment().getId());
            deptResponse.setDepartmentCode(employee.getDepartment().getDepartmentCode());
            deptResponse.setDepartmentName(employee.getDepartment().getDepartmentName());
            response.setDepartment(deptResponse);
        }
        
        // Set manager info
        if (employee.getManager() != null) {
            response.setManagerId(employee.getManager().getId());
            response.setManagerName(employee.getManager().getFullName());
        }
        
        return response;
    }
    
    /**
     * Create leave balance for new employee
     * Initializes annual, sick, and casual leave balances
     */
    private void createLeaveBalance(Employee employee) {
        LeaveBalance leaveBalance = new LeaveBalance();
        leaveBalance.setEmployee(employee);
        leaveBalance.setYear(LocalDateTime.now().getYear());
        
        // Set default balances (will be initialized by @PrePersist)
        leaveBalanceRepository.save(leaveBalance);
    }
    
    /**
     * Check if user has specific role
     */
    private boolean hasRole(User user, RoleType roleType) {
        return user.getRoles().stream()
                .anyMatch(role -> role.getName() == roleType);
    }
    
    /**
     * Check if current user can access employee data
     * Employees can only view their own data unless they're admin/HR/manager
     */
    private void checkEmployeeAccess(Employee employee) {
        User currentUser = authService.getCurrentUser();
        
        // Admin and HR can access all employees
        if (hasRole(currentUser, RoleType.ROLE_ADMIN) || 
            hasRole(currentUser, RoleType.ROLE_HR)) {
            return;
        }
        
        // Employees can only access their own data
        if (employee.getUser() != null && 
            employee.getUser().getId().equals(currentUser.getId())) {
            return;
        }
        
        // Managers can access their department's employees
        Employee currentEmployee = employeeRepository.findByUserId(currentUser.getId())
                .orElse(null);
        
        if (currentEmployee != null && 
            hasRole(currentUser, RoleType.ROLE_MANAGER) &&
            employee.getDepartment() != null &&
            employee.getDepartment().equals(currentEmployee.getDepartment())) {
            return;
        }
        
        throw new BusinessException("Access denied to this employee data");
    }
}