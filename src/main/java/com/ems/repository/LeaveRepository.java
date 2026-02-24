package com.ems.repository;

import com.ems.entity.Leave;
import com.ems.enums.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Leave entity
 */
@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {
    
    /**
     * Find all leaves for an employee
     * @param employeeId Employee ID
     * @return List of leaves
     */
    List<Leave> findByEmployeeId(Long employeeId);
    
    /**
     * Find leaves by status
     * @param status Leave status
     * @return List of leaves
     */
    List<Leave> findByStatus(LeaveStatus status);
    
    /**
     * Find leaves by employee and status with pagination
     * @param employeeId Employee ID
     * @param status Leave status
     * @param pageable Pagination parameters
     * @return Page of leaves
     */
    Page<Leave> findByEmployeeIdAndStatus(Long employeeId, LeaveStatus status, 
                                          Pageable pageable);
    
    /**
     * Find leaves by department and status
     * Used by managers to view department leaves
     * @param departmentId Department ID
     * @param status Leave status
     * @return List of leaves
     */
    List<Leave> findByEmployeeDepartmentIdAndStatus(Long departmentId, LeaveStatus status);
    
    /**
     * Find overlapping leaves for an employee
     * Used to prevent conflicting leave dates
     * @param employeeId Employee ID
     * @param startDate Start date of new leave
     * @param endDate End date of new leave
     * @return List of overlapping leaves
     */
    @Query("SELECT l FROM Leave l WHERE l.employee.id = :employeeId " +
           "AND l.status = 'APPROVED' " +
           "AND ((l.startDate <= :endDate AND l.endDate >= :startDate))")
    List<Leave> findOverlappingLeaves(@Param("employeeId") Long employeeId,
                                      @Param("startDate") LocalDate startDate,
                                      @Param("endDate") LocalDate endDate);
    
    /**
     * Find all pending leaves
     * @return List of pending leaves
     */
    List<Leave> findByStatusOrderByCreatedAtAsc(LeaveStatus status);
    
    /**
     * Custom query to get leaves with filters
     * @param employeeId Employee ID filter (optional)
     * @param status Leave status filter (optional)
     * @param pageable Pagination parameters
     * @return Page of leaves
     */
    @Query("SELECT l FROM Leave l WHERE " +
           "(:employeeId IS NULL OR l.employee.id = :employeeId) AND " +
           "(:status IS NULL OR l.status = :status) " +
           "ORDER BY l.createdAt DESC")
    Page<Leave> findLeavesWithFilters(@Param("employeeId") Long employeeId,
                                      @Param("status") LeaveStatus status,
                                      Pageable pageable);
}