
package com.example.TaskManagement.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void userGettersAndSettersTest() {

        User user = new User();

        user.setId(1L);
        user.setName("Hu");
        user.setEmail("hu@example.com");

        assertEquals(1L, user.getId());

        assertEquals(
                "Hu",
                user.getName()
        );

        assertEquals(
                "hu@example.com",
                user.getEmail()
        );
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
}
