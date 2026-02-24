package com.ems.repository;

import com.ems.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Department entity
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
    
    /**
     * Find department by code
     * @param departmentCode Department code to search
     * @return Optional containing department if found
     */
    Optional<Department> findByDepartmentCode(String departmentCode);
    
    /**
     * Find department by name
     * @param departmentName Department name to search
     * @return Optional containing department if found
     */
    Optional<Department> findByDepartmentName(String departmentName);
    
    /**
     * Check if department code exists
     * @param departmentCode Department code to check
     * @return true if department code exists
     */
    Boolean existsByDepartmentCode(String departmentCode);
    
    /**
     * Check if department name exists
     * @param departmentName Department name to check
     * @return true if department name exists
     */
    Boolean existsByDepartmentName(String departmentName);
}