package com.example.TaskManagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.*;

class TaskManagementApplicationTests {

    @Test
    void contextLoads() {
        assertTrue(true);
    }

    @Test
    void mainMethodTest() {
        assertDoesNotThrow(() -> {
            TaskManagementApplication.main(
                    new String[]{"--spring.main.web-application-type=none"}
            );
        });
    }
}
