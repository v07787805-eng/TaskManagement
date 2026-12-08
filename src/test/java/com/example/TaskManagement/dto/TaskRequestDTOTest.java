
package com.example.TaskManagement.dto;

import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.TaskPriority;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TaskRequestDTOTest {

    private static Validator validator;
    private static ValidatorFactory factory;

    @BeforeAll
    static void setUp() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        factory.close();
    }

    // Valid DTO
    @Test
    void validTaskRequestDTOTest() {

        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("Complete Spring Boot Testing");
        dto.setDescription("Write unit tests for Task API");
        dto.setStatus(TaskStatus.values()[0]);
        dto.setPriority(TaskPriority.values()[0]);
        dto.setUserId(1L);

        var violations = validator.validate(dto);

        assertTrue(violations.isEmpty());
    }

    // Title should not be blank
    @Test
    void titleBlankValidationTest() {

        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle(" ");
        dto.setDescription("Valid description");
        dto.setStatus(TaskStatus.values()[0]);
        dto.setPriority(TaskPriority.values()[0]);
        dto.setUserId(1L);

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    // Title should not exceed 100 characters
    @Test
    void titleMaxLengthValidationTest() {

        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("A".repeat(101));
        dto.setDescription("Valid description");
        dto.setStatus(TaskStatus.values()[0]);
        dto.setPriority(TaskPriority.values()[0]);
        dto.setUserId(1L);

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    // Description should not exceed 500 characters
    @Test
    void descriptionMaxLengthValidationTest() {

        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("Valid title");
        dto.setDescription("A".repeat(501));
        dto.setStatus(TaskStatus.values()[0]);
        dto.setPriority(TaskPriority.values()[0]);
        dto.setUserId(1L);

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    // Status should not be null
    @Test
    void statusNullValidationTest() {

        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("Valid title");
        dto.setDescription("Valid description");
        dto.setStatus(null);
        dto.setPriority(TaskPriority.values()[0]);
        dto.setUserId(1L);

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    // Priority should not be null
    @Test
    void priorityNullValidationTest() {

        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("Valid title");
        dto.setDescription("Valid description");
        dto.setStatus(TaskStatus.values()[0]);
        dto.setPriority(null);
        dto.setUserId(1L);

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }

    // User ID should not be null
    @Test
    void userIdNullValidationTest() {

        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle("Valid title");
        dto.setDescription("Valid description");
        dto.setStatus(TaskStatus.values()[0]);
        dto.setPriority(TaskPriority.values()[0]);
        dto.setUserId(null);

        var violations = validator.validate(dto);

        assertFalse(violations.isEmpty());
    }
}
