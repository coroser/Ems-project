package com.ems.controller;

import com.ems.BaseIntegrationTest;
import com.ems.dto.request.LeaveRequest;
import com.ems.entity.*;
import com.ems.enums.LeaveStatus;
import com.ems.enums.LeaveType;
import com.ems.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Leave Management endpoints
 */
@DisplayName("Leave API Tests")
public class LeaveControllerIntegrationTest extends BaseIntegrationTest {
    
    @Autowired
    private LeaveRepository leaveRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private LeaveBalanceRepository leaveBalanceRepository;
    
    private Employee testEmployee;
    private Department testDepartment;
    
    @BeforeEach
    public void setup() {
        // Create department
        testDepartment = new Department();
        testDepartment.setDepartmentCode("IT");
        testDepartment.setDepartmentName("IT Department");
        testDepartment = departmentRepository.save(testDepartment);
        
        // Create employee linked to employee user
        testEmployee = new Employee();
        testEmployee.setEmployeeId("EMP001");
        testEmployee.setFirstName("Test");
        testEmployee.setLastName("Employee");
        testEmployee.setEmail("employee@test.com");
        testEmployee.setDesignation("Developer");
        testEmployee.setSalary(new BigDecimal("75000"));
        testEmployee.setJoiningDate(LocalDate.now());
        testEmployee.setDepartment(testDepartment);
        testEmployee.setUser(employeeUser);
        testEmployee = employeeRepository.save(testEmployee);
        
        // Create leave balance
        LeaveBalance leaveBalance = new LeaveBalance();
        leaveBalance.setEmployee(testEmployee);
        leaveBalance.setYear(LocalDateTime.now().getYear());
        leaveBalanceRepository.save(leaveBalance);
    }
    
    @Test
    @DisplayName("Should apply for leave successfully")
    public void testApplyLeave_Success() throws Exception {
        // Arrange
        LeaveRequest request = new LeaveRequest();
        request.setLeaveType(LeaveType.ANNUAL_LEAVE);
        request.setStartDate(LocalDate.now().plusDays(7));
        request.setEndDate(LocalDate.now().plusDays(9));
        request.setReason("Family vacation");
        
        // Act & Assert
        mockMvc.perform(post("/api/leaves")
                .header("Authorization", getAuthHeader(employeeToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Leave applied successfully")))
                .andExpect(jsonPath("$.data.leaveType", is("ANNUAL_LEAVE")))
                .andExpect(jsonPath("$.data.status", is("PENDING")))
                .andExpect(jsonPath("$.data.numberOfDays", is(3)));
    }
    
    @Test
    @DisplayName("Should fail to apply leave with past dates")
    public void testApplyLeave_PastDates() throws Exception {
        // Arrange
        LeaveRequest request = new LeaveRequest();
        request.setLeaveType(LeaveType.ANNUAL_LEAVE);
        request.setStartDate(LocalDate.now().minusDays(5));
        request.setEndDate(LocalDate.now().minusDays(3));
        request.setReason("Past vacation");
        
        // Act & Assert
        mockMvc.perform(post("/api/leaves")
                .header("Authorization", getAuthHeader(employeeToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }
    
    @Test
    @DisplayName("Should fail to apply leave with invalid date range")
    public void testApplyLeave_InvalidDateRange() throws Exception {
        // Arrange
        LeaveRequest request = new LeaveRequest();
        request.setLeaveType(LeaveType.ANNUAL_LEAVE);
        request.setStartDate(LocalDate.now().plusDays(10));
        request.setEndDate(LocalDate.now().plusDays(5)); // End before start
        request.setReason("Invalid dates");
        
        // Act & Assert
        mockMvc.perform(post("/api/leaves")
                .header("Authorization", getAuthHeader(employeeToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)));
    }
    
    @Test
    @DisplayName("Should fail to apply leave with insufficient balance")
    public void testApplyLeave_InsufficientBalance() throws Exception {
        // Arrange - Request more days than available
        LeaveRequest request = new LeaveRequest();
        request.setLeaveType(LeaveType.ANNUAL_LEAVE);
        request.setStartDate(LocalDate.now().plusDays(7));
        request.setEndDate(LocalDate.now().plusDays(30)); // 24 days
        request.setReason("Long vacation");
        
        // Act & Assert
        mockMvc.perform(post("/api/leaves")
                .header("Authorization", getAuthHeader(employeeToken))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", containsString("Insufficient")));
    }
    
    @Test
    @DisplayName("Should get all leaves for employee")
    public void testGetAllLeaves_Success() throws Exception {
        // Arrange - Create test leave
        Leave leave = new Leave();
        leave.setEmployee(testEmployee);
        leave.setLeaveType(LeaveType.ANNUAL_LEAVE);
        leave.setStartDate(LocalDate.now().plusDays(7));
        leave.setEndDate(LocalDate.now().plusDays(9));
        leave.setReason("Test leave");
        leave.setStatus(LeaveStatus.PENDING);
        leaveRepository.save(leave);
        
        // Act & Assert
        mockMvc.perform(get("/api/leaves")
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(1))));
    }
    
    @Test
    @DisplayName("Should approve leave as admin")
    public void testApproveLeave_Success() throws Exception {
        // Arrange - Create pending leave
        Leave leave = new Leave();
        leave.setEmployee(testEmployee);
        leave.setLeaveType(LeaveType.ANNUAL_LEAVE);
        leave.setStartDate(LocalDate.now().plusDays(7));
        leave.setEndDate(LocalDate.now().plusDays(9));
        leave.setReason("Test leave");
        leave.setStatus(LeaveStatus.PENDING);
        leave = leaveRepository.save(leave);
        
        // Create admin employee
        Employee adminEmployee = new Employee();
        adminEmployee.setEmployeeId("ADMIN001");
        adminEmployee.setFirstName("Admin");
        adminEmployee.setLastName("User");
        adminEmployee.setEmail("admin@test.com");
        adminEmployee.setDesignation("Admin");
        adminEmployee.setSalary(new BigDecimal("100000"));
        adminEmployee.setJoiningDate(LocalDate.now());
        adminEmployee.setDepartment(testDepartment);
        adminEmployee.setUser(adminUser);
        employeeRepository.save(adminEmployee);
        
        // Act & Assert
        mockMvc.perform(put("/api/leaves/" + leave.getId() + "/approve")
                .header("Authorization", getAuthHeader(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.status", is("APPROVED")));
    }
    
    @Test
    @DisplayName("Should reject leave as admin")
    public void testRejectLeave_Success() throws Exception {
        // Arrange - Create pending leave
        Leave leave = new Leave();
        leave.setEmployee(testEmployee);
        leave.setLeaveType(LeaveType.ANNUAL_LEAVE);
        leave.setStartDate(LocalDate.now().plusDays(7));
        leave.setEndDate(LocalDate.now().plusDays(9));
        leave.setReason("Test leave");
        leave.setStatus(LeaveStatus.PENDING);
        leave = leaveRepository.save(leave);
        
        // Create admin employee
        Employee adminEmployee = new Employee();
        adminEmployee.setEmployeeId("ADMIN001");
        adminEmployee.setFirstName("Admin");
        adminEmployee.setLastName("User");
        adminEmployee.setEmail("admin@test.com");
        adminEmployee.setDesignation("Admin");
        adminEmployee.setSalary(new BigDecimal("100000"));
        adminEmployee.setJoiningDate(LocalDate.now());
        adminEmployee.setDepartment(testDepartment);
        adminEmployee.setUser(adminUser);
        employeeRepository.save(adminEmployee);
        
        // Act & Assert
        mockMvc.perform(put("/api/leaves/" + leave.getId() + "/reject")
                .header("Authorization", getAuthHeader(adminToken))
                .param("reason", "Not enough coverage"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.status", is("REJECTED")))
                .andExpect(jsonPath("$.data.rejectionReason", is("Not enough coverage")));
    }
    
    @Test
    @DisplayName("Should get leave balance")
    public void testGetLeaveBalance_Success() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/leaves/balance/" + testEmployee.getId())
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.totalAnnualLeave", is(20)))
                .andExpect(jsonPath("$.data.remainingAnnualLeave", is(20)));
    }
    
    @Test
    @DisplayName("Should cancel pending leave")
    public void testCancelLeave_Success() throws Exception {
        // Arrange - Create pending leave
        Leave leave = new Leave();
        leave.setEmployee(testEmployee);
        leave.setLeaveType(LeaveType.ANNUAL_LEAVE);
        leave.setStartDate(LocalDate.now().plusDays(7));
        leave.setEndDate(LocalDate.now().plusDays(9));
        leave.setReason("Test leave");
        leave.setStatus(LeaveStatus.PENDING);
        leave = leaveRepository.save(leave);
        
        // Act & Assert
        mockMvc.perform(delete("/api/leaves/" + leave.getId())
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isNoContent())
                .andExpect(jsonPath("$.success", is(true)));
    }
}