package com.ems.repository;

import com.ems.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Employee entity
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
    /**
     * Find employee by email
     * @param email Email to search
     * @return Optional containing employee if found
     */
    Optional<Employee> findByEmail(String email);
    
    /**
     * Find employee by employee ID
     * @param employeeId Employee ID to search
     * @return Optional containing employee if found
     */
    Optional<Employee> findByEmployeeId(String employeeId);
    
    /**
     * Find all employees in a department
     * @param departmentId Department ID
     * @return List of employees
     */
    List<Employee> findByDepartmentId(Long departmentId);
    
    /**
     * Find employees by name (first name or last name) with pagination
     * Used for search functionality
     * @param firstName First name to search (partial match)
     * @param lastName Last name to search (partial match)
     * @param pageable Pagination parameters
     * @return Page of employees
     */
    Page<Employee> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
            String firstName, String lastName, Pageable pageable);
    
    /**
     * Find employee by user ID
     * Used to get employee from authenticated user
     * @param userId User ID
     * @return Optional containing employee if found
     */
    Optional<Employee> findByUserId(Long userId);
    
    /**
     * Custom query to search employees by multiple criteria
     * @param search Search term (matches first name, last name, email, or employee ID)
     * @param departmentId Department ID filter (optional)
     * @param pageable Pagination parameters
     * @return Page of employees
     */
    @Query("SELECT e FROM Employee e WHERE " +
           "(:search IS NULL OR " +
           "LOWER(e.firstName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.employeeId) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
           "(:departmentId IS NULL OR e.department.id = :departmentId)")
    Page<Employee> searchEmployees(@Param("search") String search,
                                   @Param("departmentId") Long departmentId,
                                   Pageable pageable);
    
    /**
     * Check if email exists
     * @param email Email to check
     * @return true if email exists
     */
    Boolean existsByEmail(String email);
    
    /**
     * Check if employee ID exists
     * @param employeeId Employee ID to check
     * @return true if employee ID exists
     */
    Boolean existsByEmployeeId(String employeeId);
}