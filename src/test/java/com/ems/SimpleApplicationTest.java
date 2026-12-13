package com.ems;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
public class SimpleApplicationTest {
    
    @Test
    public void contextLoads() {
        assertTrue(true, "Context loaded successfully");
    }
}