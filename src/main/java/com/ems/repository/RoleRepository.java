package com.ems.repository;

import com.ems.entity.Role;
import com.ems.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Role entity
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * Find role by name
     * @param name RoleType enum value
     * @return Optional containing role if found
     */
    Optional<Role> findByName(RoleType name);
    
    /**
     * Check if role exists by name
     * @param name RoleType enum value
     * @return true if role exists
     */
    Boolean existsByName(RoleType name);
}