
package com.example.TaskManagement.model;

import com.example.TaskManagement.dto.UserDTO;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskTest {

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

        assertEquals(
                "Complete Spring Boot Testing",
                task.getTitle()
        );

        assertEquals(
                "Write unit tests",
                task.getDescription()
        );

        assertEquals(
                TaskStatus.values()[0],
                task.getStatus()
        );

        assertEquals(
                TaskPriority.values()[0],
                task.getPriority()
        );

        assertEquals(
                LocalDate.of(2026, 12, 15),
                task.getDueDate()
        );

        assertSame(user, task.getAssignedUser());
    }

    @Test
    void taskDefaultConstructorTest() {

        Task task = new Task();

        assertNotNull(task);
    }

    @Test
    void taskAssignedUserTest() {

        Task task = new Task();

        User user = new User();

        user.setName("Hu");
        user.setEmail("hu@example.com");

        task.setAssignedUser(user);

        assertNotNull(task.getAssignedUser());

        assertEquals(
                "Hu",
                task.getAssignedUser().getName()
        );

        assertEquals(
                "hu@example.com",
                task.getAssignedUser().getEmail()
        );
    }
}
