
package com.example.TaskManagement.model;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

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

    @Test
    void userDefaultConstructorTest() {

        User user = new User();

        assertNotNull(user);
    }

    @Test
    void userEmptyFieldsTest() {

        User user = new User();

        assertNull(user.getId());
        assertNull(user.getName());
        assertNull(user.getEmail());
    }

    @Test
    void getTasksTest() {

        User user = new User();

        List<Task> tasks = new ArrayList<>();

        user.setTasks(tasks);

        assertEquals(tasks, user.getTasks());
    }

    @Test
    void setTasksTest() {

        User user = new User();

        List<Task> tasks = new ArrayList<>();

        user.setTasks(tasks);

        assertNotNull(user.getTasks());
        assertEquals(0, user.getTasks().size());
    }
}
