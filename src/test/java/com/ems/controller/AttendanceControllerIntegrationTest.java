package com.ems.controller;

import com.ems.BaseIntegrationTest;
import com.ems.entity.Attendance;
import com.ems.entity.Department;
import com.ems.entity.Employee;
import com.ems.enums.AttendanceStatus;
import com.ems.repository.AttendanceRepository;
import com.ems.repository.DepartmentRepository;
import com.ems.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for Attendance Management endpoints
 */
@DisplayName("Attendance API Tests")
public class AttendanceControllerIntegrationTest extends BaseIntegrationTest {
    
    @Autowired
    private AttendanceRepository attendanceRepository;
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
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
    }
    
    @Test
    @DisplayName("Should check in successfully")
    public void testCheckIn_Success() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/attendance/check-in")
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Checked in successfully")))
                .andExpect(jsonPath("$.data.date", is(LocalDate.now().toString())))
                .andExpect(jsonPath("$.data.status", is("PRESENT")))
                .andExpect(jsonPath("$.data.checkInTime", notNullValue()));
    }
    
    @Test
    @DisplayName("Should fail to check in twice")
    public void testCheckIn_AlreadyCheckedIn() throws Exception {
        // Arrange - Check in once
        mockMvc.perform(post("/api/attendance/check-in")
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isCreated());
        
        // Act & Assert - Try to check in again
        mockMvc.perform(post("/api/attendance/check-in")
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", containsString("already marked")));
    }
    
    @Test
    @DisplayName("Should check out successfully")
    public void testCheckOut_Success() throws Exception {
        // Arrange - Check in first
        mockMvc.perform(post("/api/attendance/check-in")
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isCreated());
        
        // Wait a moment
        Thread.sleep(1000);
        
        // Act & Assert - Check out
        mockMvc.perform(post("/api/attendance/check-out")
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.message", is("Checked out successfully")))
                .andExpect(jsonPath("$.data.checkOutTime", notNullValue()))
                .andExpect(jsonPath("$.data.workingMinutes", notNullValue()));
    }
    
    @Test
    @DisplayName("Should fail to check out without checking in")
    public void testCheckOut_NoCheckIn() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/api/attendance/check-out")
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success", is(false)))
                .andExpect(jsonPath("$.message", containsString("No check-in record")));
    }
    
    @Test
    @DisplayName("Should get attendance records by employee")
    public void testGetAttendanceByEmployee_Success() throws Exception {
        // Arrange - Create attendance records
        Attendance attendance1 = new Attendance();
        attendance1.setEmployee(testEmployee);
        attendance1.setDate(LocalDate.now().minusDays(1));
        attendance1.setCheckInTime(LocalTime.of(9, 0));
        attendance1.setCheckOutTime(LocalTime.of(17, 0));
        attendance1.setStatus(AttendanceStatus.PRESENT);
        attendanceRepository.save(attendance1);
        
        Attendance attendance2 = new Attendance();
        attendance2.setEmployee(testEmployee);
        attendance2.setDate(LocalDate.now().minusDays(2));
        attendance2.setCheckInTime(LocalTime.of(9, 15));
        attendance2.setCheckOutTime(LocalTime.of(17, 30));
        attendance2.setStatus(AttendanceStatus.PRESENT);
        attendanceRepository.save(attendance2);
        
        // Act & Assert
        mockMvc.perform(get("/api/attendance/employee/" + testEmployee.getId())
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(2))));
    }
    
    @Test
    @DisplayName("Should get today's attendance as admin")
    public void testGetTodayAttendance_Success() throws Exception {
        // Arrange - Create attendance for today
        Attendance attendance = new Attendance();
        attendance.setEmployee(testEmployee);
        attendance.setDate(LocalDate.now());
        attendance.setCheckInTime(LocalTime.of(9, 0));
        attendance.setStatus(AttendanceStatus.PRESENT);
        attendanceRepository.save(attendance);
        
        // Act & Assert
        mockMvc.perform(get("/api/attendance/today")
                .header("Authorization", getAuthHeader(adminToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success", is(true)))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))));
    }
    
    @Test
    @DisplayName("Should fail to get today's attendance as regular employee")
    public void testGetTodayAttendance_Forbidden() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/attendance/today")
                .header("Authorization", getAuthHeader(employeeToken)))
                .andExpect(status().isForbidden());
    }
}