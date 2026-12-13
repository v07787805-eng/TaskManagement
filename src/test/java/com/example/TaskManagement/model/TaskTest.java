package com.example.TaskManagement.model;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

    private ValidatorFactory validatorFactory;
    private Validator validator;

    @BeforeEach
    void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterEach
    void tearDown() {
        validatorFactory.close();
    }

    // GETTERS AND SETTERS TEST

    @Test
    void taskGettersAndSettersTest() {

        Task task = new Task();

        User user = new User();
        user.setName("Hu");
        user.setEmail("hu@example.com");

        task.setId(1L);
        task.setTitle("Complete Spring Boot Testing");
        task.setDescription("Write unit tests");
        task.setStatus(TaskStatus.values()[0]);
        task.setPriority(TaskPriority.values()[0]);
        task.setDueDate(LocalDate.of(2026, 12, 15));
        task.setAssignedUser(user);

        assertEquals(1L, task.getId());
        assertEquals("Complete Spring Boot Testing", task.getTitle());
        assertEquals("Write unit tests", task.getDescription());
        assertEquals(TaskStatus.values()[0], task.getStatus());
        assertEquals(TaskPriority.values()[0], task.getPriority());
        assertEquals(LocalDate.of(2026, 12, 15), task.getDueDate());
        assertSame(user, task.getAssignedUser());
    }

    // DEFAULT CONSTRUCTOR TEST

    @Test
    void taskDefaultConstructorTest() {

        Task task = new Task();

        assertNotNull(task);
    }

    // ASSIGNED USER TEST

    @Test
    void taskAssignedUserTest() {

        Task task = new Task();

        User user = new User();
        user.setName("Hu");
        user.setEmail("hu@example.com");

        task.setAssignedUser(user);

        assertNotNull(task.getAssignedUser());
        assertEquals("Hu", task.getAssignedUser().getName());
        assertEquals("hu@example.com", task.getAssignedUser().getEmail());
    }

    // HELPER METHOD

    private Task createValidTask() {

        Task task = new Task(
                "Complete project",
                "Finish Spring Boot project",
                TaskStatus.values()[0],
                TaskPriority.values()[0],
                LocalDate.now().plusDays(5)
        );

        User user = new User("Hu", "hu@example.com");
        task.setAssignedUser(user);

        return task;
    }

    // VALID TASK TEST

    @Test
    void validTaskValidationTest() {

        Task task = createValidTask();

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertTrue(violations.isEmpty());
    }

    // BLANK TITLE TEST

    @Test
    void blankTitleValidationTest() {

        Task task = createValidTask();
        task.setTitle("");

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertFalse(violations.isEmpty());
        assertTrue(
                violations.stream()
                        .anyMatch(v -> v.getPropertyPath().toString().equals("title"))
        );
    }

    // NULL TITLE TEST

    @Test
    void nullTitleValidationTest() {

        Task task = createValidTask();
        task.setTitle(null);

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertFalse(violations.isEmpty());
    }

    // TITLE MAX LENGTH TEST

    @Test
    void titleExceedingMaxLengthValidationTest() {

        Task task = createValidTask();
        task.setTitle("A".repeat(101));

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertFalse(violations.isEmpty());
    }

    // DESCRIPTION MAX LENGTH TEST

    @Test
    void descriptionExceedingMaxLengthValidationTest() {

        Task task = createValidTask();
        task.setDescription("A".repeat(501));

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertFalse(violations.isEmpty());
    }

    // NULL STATUS TEST

    @Test
    void nullStatusValidationTest() {

        Task task = createValidTask();
        task.setStatus(null);

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertFalse(violations.isEmpty());
    }

    // NULL PRIORITY TEST

    @Test
    void nullPriorityValidationTest() {

        Task task = createValidTask();
        task.setPriority(null);

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertFalse(violations.isEmpty());
    }

    // PAST DUE DATE TEST

    @Test
    void pastDueDateValidationTest() {

        Task task = createValidTask();
        task.setDueDate(LocalDate.now().minusDays(1));

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertFalse(violations.isEmpty());
    }

    // NULL DUE DATE TEST

    @Test
    void nullDueDateValidationTest() {

        Task task = createValidTask();
        task.setDueDate(null);

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertFalse(violations.isEmpty());
    }

    // NULL ASSIGNED USER TEST

    @Test
    void nullAssignedUserValidationTest() {

        Task task = createValidTask();
        task.setAssignedUser(null);

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertFalse(violations.isEmpty());
    }

    // PRESENT DUE DATE TEST

    @Test
    void presentDueDateValidationTest() {

        Task task = createValidTask();
        task.setDueDate(LocalDate.now());

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertTrue(violations.isEmpty());
    }

    // FUTURE DUE DATE TEST

    @Test
    void futureDueDateValidationTest() {

        Task task = createValidTask();
        task.setDueDate(LocalDate.now().plusDays(10));

        Set<ConstraintViolation<Task>> violations =
                validator.validate(task);

        assertTrue(violations.isEmpty());
    }
}
