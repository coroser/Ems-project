package com.ems.repository;

import com.ems.entity.LeaveBalance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for LeaveBalance entity
 */
@Repository
public interface LeaveBalanceRepository extends JpaRepository<LeaveBalance, Long> {
    
    /**
     * Find leave balance by employee and year
     * @param employeeId Employee ID
     * @param year Year
     * @return Optional containing leave balance if found
     */
    Optional<LeaveBalance> findByEmployeeIdAndYear(Long employeeId, Integer year);
    
    /**
     * Find leave balance by employee (current year)
     * @param employeeId Employee ID
     * @return Optional containing leave balance if found
     */
    Optional<LeaveBalance> findByEmployeeId(Long employeeId);
    
    /**
     * Check if leave balance exists for employee
     * @param employeeId Employee ID
     * @return true if leave balance exists
     */
    Boolean existsByEmployeeId(Long employeeId);
}