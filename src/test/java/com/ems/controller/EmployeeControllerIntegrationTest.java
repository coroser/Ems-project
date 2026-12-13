package com.ems.controller;

import com.ems.BaseIntegrationTest;
import com.ems.dto.request.EmployeeRequest;
import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.enums.Gender;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Employee Management endpoints
 */
@DisplayName("Employee API Tests")
public class EmployeeControllerIntegrationTest extends BaseIntegrationTest {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    private Department testDepartment;
    
    @BeforeEach
    public void setup() {
        // Create test department
        testDepartment = new Department();
        testDepartment.setDepartmentCode("IT");
        testDepartment.setDepartmentName("Information Technology");
        testDepartment.setDescription("IT Department");
        testDepartment = departmentRepository.save(testDepartment);
    }
    
    @Test
    @DisplayName("Should create employee successfully as admin")
    public void testCreateEmployee_Success_AsAdmin() throws Exception {
        // Arrange
        EmployeeRequest request = createEmployeeRequest("EMP001");
        
        // Act & Assert
        mockMvc.perform(post("/api/employees")
                .header("Authorization", getAuthHeader(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Employee created successfully")))
                .andExpect(jsonPath("$.data.employeeId", is("EMP001")))
                .andExpect(jsonPath("$.data.firstName", is("John")))
                .andExpect(jsonPath("$.data.lastName", is("Doe")))
                .andExpect(jsonPath("$.data.email", is("john.doe@test.com")));
    }
    
    @Test
    @DisplayName("Should create employee successfully as HR")
    public void testCreateEmployee_Success_AsHR() throws Exception {
        // Arrange
        EmployeeRequest request = createEmployeeRequest("EMP002");
        request.setEmail("jane.doe@test.com");
        
        // Act & Assert
        mockMvc.perform(post("/api/employees")
                .header("Authorization", getAuthHeader(hrToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)));
    }
    
    @Test
    @DisplayName("Should fail to create employee as regular employee")
    public void testCreateEmployee_Forbidden_AsEmployee() throws Exception {
        // Arrange
        EmployeeRequest request = createEmployeeRequest("EMP003");
        
        // Act & Assert
        mockMvc.perform(post("/api/employees")
                .header("Authorization", getAuthHeader(employeeToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }
    
    @Test
    @DisplayName("Should fail to create employee with duplicate employee ID")
    public void testCreateEmployee_DuplicateEmployeeId() throws Exception {
        // Arrange - Create first employee
        Employee existingEmployee = createTestEmployee("EMP001", "existing@test.com");
        employeeRepository.save(existingEmployee);
        
        // Create request with duplicate employee ID
        EmployeeRequest request = createEmployeeRequest("EMP001");
        request.setEmail("different@test.com");
        
        // Act & Assert
        mockMvc.perform(post("/api/employees")
                .header("Authorization", getAuthHeader(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", containsString("Employee ID already exists")));
    }
    
    @Test
    @DisplayName("Should fail to create employee with duplicate email")
    public void testCreateEmployee_DuplicateEmail() throws Exception {
        // Arrange - Create first employee
        Employee existingEmployee = createTestEmployee("EMP001", "duplicate@test.com");
        employeeRepository.save(existingEmployee);
        
        // Create request with duplicate email
        EmployeeRequest request = createEmployeeRequest("EMP002");
        request.setEmail("duplicate@test.com");
        
        // Act & Assert
        mockMvc.perform(post("/api/employees")
                .header("Authorization", getAuthHeader(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", containsString("Email already exists")));
    }
    
    @Test
    @DisplayName("Should get all employees with pagination")
    public void testGetAllEmployees_Success() throws Exception {
        // Arrange - Create test employees
        for (int i = 1; i <= 5; i++) {
            Employee emp = createTestEmployee("EMP00" + i, "emp" + i + "@test.com");
            employeeRepository.save(emp);
        }
        
        // Act & Assert
        mockMvc.perform(get("/api/employees")
                .header("Authorization", getAuthHeader(adminToken))
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(5))));
    }
    
    @Test
    @DisplayName("Should search employees by name")
    public void testSearchEmployees_Success() throws Exception {
        // Arrange
        Employee emp = createTestEmployee("EMP001", "searchable@test.com");
        emp.setFirstName("Searchable");
        emp.setLastName("Employee");
        employeeRepository.save(emp);
        
        // Act & Assert
        mockMvc.perform(get("/api/employees")
                .header("Authorization", getAuthHeader(adminToken))
                .param("search", "Searchable"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.content[0].firstName", is("Searchable")));
    }
    
    @Test
    @DisplayName("Should get employee by ID")
    public void testGetEmployeeById_Success() throws Exception {
        // Arrange
        Employee emp = createTestEmployee("EMP001", "getbyid@test.com");
        emp = employeeRepository.save(emp);
        
        // Act & Assert
        mockMvc.perform(get("/api/employees/" + emp.getId())
                .header("Authorization", getAuthHeader(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.employeeId", is("EMP001")));
    }
    
    @Test
    @DisplayName("Should fail to get non-existent employee")
    public void testGetEmployeeById_NotFound() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/employees/99999")
                .header("Authorization", getAuthHeader(adminToken)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success", is(false)));
    }
    
    @Test
    @DisplayName("Should update employee successfully")
    public void testUpdateEmployee_Success() throws Exception {
        // Arrange
        Employee emp = createTestEmployee("EMP001", "update@test.com");
        emp = employeeRepository.save(emp);
        
        EmployeeRequest updateRequest = createEmployeeRequest("EMP001");
        updateRequest.setEmail("update@test.com");
        updateRequest.setDesignation("Senior Developer"); // Updated
        updateRequest.setSalary(new BigDecimal("90000")); // Updated
        
        // Act & Assert
        mockMvc.perform(put("/api/employees/" + emp.getId())
                .header("Authorization", getAuthHeader(adminToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.designation", is("Senior Developer")))
                .andExpect(jsonPath("$.data.salary", is(90000)));
    }
    
    @Test
    @DisplayName("Should delete employee successfully")
    public void testDeleteEmployee_Success() throws Exception {
        // Arrange
        Employee emp = createTestEmployee("EMP001", "delete@test.com");
        emp = employeeRepository.save(emp);
        
        // Act & Assert
        mockMvc.perform(delete("/api/employees/" + emp.getId())
                .header("Authorization", getAuthHeader(adminToken)))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.success", is(true)));
    }
    
    @Test
    @DisplayName("Should fail to delete employee as HR")
    public void testDeleteEmployee_Forbidden_AsHR() throws Exception {
        // Arrange
        Employee emp = createTestEmployee("EMP001", "delete@test.com");
        emp = employeeRepository.save(emp);
        
        // Act & Assert
        mockMvc.perform(delete("/api/employees/" + emp.getId())
                .header("Authorization", getAuthHeader(hrToken)))
                .andExpect(status().isForbidden());
    }
    
    @Test
    @DisplayName("Should get employees by department")
    public void testGetEmployeesByDepartment_Success() throws Exception {
        // Arrange
        for (int i = 1; i <= 3; i++) {
            Employee emp = createTestEmployee("EMP00" + i, "dept" + i + "@test.com");
            employeeRepository.save(emp);
        }
        
        // Act & Assert
        mockMvc.perform(get("/api/employees/department/" + testDepartment.getId())
                .header("Authorization", getAuthHeader(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(3))));
    }
    
    // Helper methods
    
    private EmployeeRequest createEmployeeRequest(String employeeId) {
        EmployeeRequest request = new EmployeeRequest();
        request.setEmployeeId(employeeId);
        request.setFirstName("John");
        request.setLastName("Doe");
        request.setEmail("john.doe@test.com");
        request.setPhone("9876543210");
        request.setDateOfBirth(LocalDate.of(1990, 5, 15));
        request.setGender(Gender.MALE);
        request.setDesignation("Software Engineer");
        request.setSalary(new BigDecimal("75000"));
        request.setJoiningDate(LocalDate.of(2024, 1, 15));
        request.setDepartmentId(testDepartment.getId());
        return request;
    }
    
    private Employee createTestEmployee(String employeeId, String email) {
        Employee employee = new Employee();
        employee.setEmployeeId(employeeId);
        employee.setFirstName("Test");
        employee.setLastName("Employee");
        employee.setEmail(email);
        employee.setDesignation("Developer");
        employee.setSalary(new BigDecimal("75000"));
        employee.setJoiningDate(LocalDate.now());
        employee.setDepartment(testDepartment);
        return employee;
    }
}