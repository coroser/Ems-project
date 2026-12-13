package com.ems;

import com.ems.entity.Role;
import com.ems.entity.User;
import com.ems.enums.RoleType;
import com.ems.repository.RoleRepository;
import com.ems.repository.UserRepository;
import com.ems.security.JwtTokenProvider;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public abstract class BaseIntegrationTest {
    
    @Autowired
    protected MockMvc mockMvc;
    
    @Autowired
    protected ObjectMapper objectMapper;
    
    @Autowired
    protected RoleRepository roleRepository;
    
    @Autowired
    protected UserRepository userRepository;
    
    @Autowired
    protected PasswordEncoder passwordEncoder;
    
    @Autowired
    protected JwtTokenProvider jwtTokenProvider;
    
    protected Role adminRole;
    protected Role hrRole;
    protected Role managerRole;
    protected Role employeeRole;
    
    protected User adminUser;
    protected User hrUser;
    protected User managerUser;
    protected User employeeUser;
    
    protected String adminToken;
    protected String hrToken;
    protected String managerToken;
    protected String employeeToken;
    
    @BeforeEach
    public void baseSetup() {
        try {
            createRoles();
            createUsers();
            generateTokens();
        } catch (Exception e) {
            System.err.println("Error in baseSetup: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    private void createRoles() {
        adminRole = createRoleIfNotExists(RoleType.ROLE_ADMIN);
        hrRole = createRoleIfNotExists(RoleType.ROLE_HR);
        managerRole = createRoleIfNotExists(RoleType.ROLE_MANAGER);
        employeeRole = createRoleIfNotExists(RoleType.ROLE_EMPLOYEE);
    }
    
    private Role createRoleIfNotExists(RoleType roleType) {
        return roleRepository.findByName(roleType)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setName(roleType);
                    role.setDescription(roleType.name());
                    return roleRepository.saveAndFlush(role);
                });
    }
    
    private void createUsers() {
        // Use unique emails for each test run to avoid conflicts
        String timestamp = String.valueOf(System.currentTimeMillis());
        
        adminUser = createUserIfNotExists("admin_" + timestamp, "admin_" + timestamp + "@test.com", 
                "admin123", new HashSet<>(Collections.singletonList(adminRole)));
        
        hrUser = createUserIfNotExists("hr_" + timestamp, "hr_" + timestamp + "@test.com", 
                "hr123", new HashSet<>(Collections.singletonList(hrRole)));
        
        managerUser = createUserIfNotExists("manager_" + timestamp, "manager_" + timestamp + "@test.com", 
                "manager123", new HashSet<>(Collections.singletonList(managerRole)));
        
        employeeUser = createUserIfNotExists("employee_" + timestamp, "employee_" + timestamp + "@test.com", 
                "employee123", new HashSet<>(Collections.singletonList(employeeRole)));
    }
    
    private User createUserIfNotExists(String username, String email, String password, Set<Role> roles) {
        return userRepository.findByUsername(username)
                .orElseGet(() -> {
                    User user = new User();
                    user.setUsername(username);
                    user.setEmail(email);
                    user.setPassword(passwordEncoder.encode(password));
                    user.setIsActive(true);
                    user.setRoles(roles);
                    return userRepository.saveAndFlush(user);
                });
    }
    
    private void generateTokens() {
        adminToken = generateToken(adminUser, RoleType.ROLE_ADMIN);
        hrToken = generateToken(hrUser, RoleType.ROLE_HR);
        managerToken = generateToken(managerUser, RoleType.ROLE_MANAGER);
        employeeToken = generateToken(employeeUser, RoleType.ROLE_EMPLOYEE);
    }
    
    private String generateToken(User user, RoleType roleType) {
        Authentication authentication = new UsernamePasswordAuthenticationToken(
                user.getUsername(),
                null,
                Collections.singletonList(new SimpleGrantedAuthority(roleType.name()))
        );
        return jwtTokenProvider.generateToken(authentication);
    }
    
    protected String getAuthHeader(String token) {
        return "Bearer " + token;
    }
}