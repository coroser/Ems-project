package com.ems.repository;

import com.ems.entity.Attendance;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Attendance entity
 */
@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    
    /**
     * Find attendance by employee and date
     * Unique constraint ensures one record per employee per day
     * @param employeeId Employee ID
     * @param date Date
     * @return Optional containing attendance if found
     */
    Optional<Attendance> findByEmployeeIdAndDate(Long employeeId, LocalDate date);
    
    /**
     * Find all attendance records for a specific date
     * Used to view today's attendance
     * @param date Date
     * @return List of attendance records
     */
    List<Attendance> findByDate(LocalDate date);
    
    /**
     * Find attendance records for an employee within date range
     * @param employeeId Employee ID
     * @param startDate Start date
     * @param endDate End date
     * @param pageable Pagination parameters
     * @return Page of attendance records
     */
    Page<Attendance> findByEmployeeIdAndDateBetween(Long employeeId, 
                                                     LocalDate startDate, 
                                                     LocalDate endDate, 
                                                     Pageable pageable);
    
    /**
     * Find attendance records within date range
     * @param startDate Start date
     * @param endDate End date
     * @return List of attendance records
     */
    List<Attendance> findByDateBetween(LocalDate startDate, LocalDate endDate);
    
    /**
     * Custom query to get attendance report with department filter
     * @param startDate Start date
     * @param endDate End date
     * @param departmentId Department ID filter (optional)
     * @return List of attendance records
     */
    @Query("SELECT a FROM Attendance a WHERE " +
           "a.date BETWEEN :startDate AND :endDate AND " +
           "(:departmentId IS NULL OR a.employee.department.id = :departmentId) " +
           "ORDER BY a.date DESC, a.employee.firstName ASC")
    List<Attendance> findAttendanceReport(@Param("startDate") LocalDate startDate,
                                         @Param("endDate") LocalDate endDate,
                                         @Param("departmentId") Long departmentId);
    
    /**
     * Check if attendance exists for employee on a specific date
     * @param employeeId Employee ID
     * @param date Date
     * @return true if attendance record exists
     */
    Boolean existsByEmployeeIdAndDate(Long employeeId, LocalDate date);
}