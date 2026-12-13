
package com.example.TaskManagement.model;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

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
    void userGettersAndSettersTest() {

        User user = new User();

        user.setId(1L);
        user.setName("Hu");
        user.setEmail("hu@example.com");

        assertEquals(1L, user.getId());
        assertEquals("Hu", user.getName());
        assertEquals("hu@example.com", user.getEmail());
    }

    // DEFAULT CONSTRUCTOR TEST

    @Test
    void userDefaultConstructorTest() {

        User user = new User();

        assertNotNull(user);
    }

    // EMPTY FIELDS TEST

    @Test
    void userEmptyFieldsTest() {

        User user = new User();

        assertNull(user.getId());
        assertNull(user.getName());
        assertNull(user.getEmail());
    }

    // GET TASKS TEST


    @Test
    void getTasksTest() {

        User user = new User();

        Task task = new Task();
        task.setTitle("Complete testing");
        task.setDescription("Mutation testing");
        task.setStatus(TaskStatus.PENDING);
        task.setPriority(TaskPriority.HIGH);

        List<Task> tasks = new ArrayList<>();
        tasks.add(task);

        user.setTasks(tasks);

        assertEquals(tasks, user.getTasks());
        assertEquals(1, user.getTasks().size());
        assertSame(tasks, user.getTasks());
    }


    // SET TASKS TEST

    @Test
    void setTasksTest() {

        User user = new User();

        List<Task> tasks = new ArrayList<>();

        user.setTasks(tasks);

        assertNotNull(user.getTasks());
        assertEquals(0, user.getTasks().size());
    }

    // PARAMETERIZED CONSTRUCTOR TEST

    @Test
    void userParameterizedConstructorTest() {

        User user = new User("Hu", "hu@example.com");

        assertEquals("Hu", user.getName());
        assertEquals("hu@example.com", user.getEmail());
    }

    // VALID USER HELPER METHOD

    private User createValidUser() {

        return new User("Hu", "hu@example.com");
    }

    // VALID USER TEST

    @Test
    void validUserValidationTest() {

        User user = createValidUser();

        Set<ConstraintViolation<User>> violations =
                validator.validate(user);

        assertTrue(violations.isEmpty());
    }

    // BLANK NAME TEST

    @Test
    void blankNameValidationTest() {

        User user = createValidUser();
        user.setName("");

        Set<ConstraintViolation<User>> violations =
                validator.validate(user);

        assertFalse(violations.isEmpty());
    }

    // NULL NAME TEST

    @Test
    void nullNameValidationTest() {

        User user = createValidUser();
        user.setName(null);

        Set<ConstraintViolation<User>> violations =
                validator.validate(user);

        assertFalse(violations.isEmpty());
    }

    // NAME MAX LENGTH TEST

    @Test
    void nameExceedingMaxLengthValidationTest() {

        User user = createValidUser();
        user.setName("A".repeat(101));

        Set<ConstraintViolation<User>> violations =
                validator.validate(user);

        assertFalse(violations.isEmpty());
    }

    // BLANK EMAIL TEST

    @Test
    void blankEmailValidationTest() {

        User user = createValidUser();
        user.setEmail("");

        Set<ConstraintViolation<User>> violations =
                validator.validate(user);

        assertFalse(violations.isEmpty());
    }

    // NULL EMAIL TEST

    @Test
    void nullEmailValidationTest() {

        User user = createValidUser();
        user.setEmail(null);

        Set<ConstraintViolation<User>> violations =
                validator.validate(user);

        assertFalse(violations.isEmpty());
    }

    // INVALID EMAIL TEST

    @Test
    void invalidEmailValidationTest() {

        User user = createValidUser();
        user.setEmail("invalid-email");

        Set<ConstraintViolation<User>> violations =
                validator.validate(user);

        assertFalse(violations.isEmpty());
    }

    // EMAIL MAX LENGTH TEST

    @Test
    void emailExceedingMaxLengthValidationTest() {

        User user = createValidUser();
        user.setEmail("a".repeat(141) + "@gmail.com");

        Set<ConstraintViolation<User>> violations =
                validator.validate(user);

        assertFalse(violations.isEmpty());
    }
}
