
package com.example.TaskManagement.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserDTOTest {

    @Test
    void userDTOGettersAndSettersTest() {

        UserDTO dto = new UserDTO();

        dto.setName("Hu");
        dto.setEmail("hu@example.com");

        assertEquals("Hu", dto.getName());

        assertEquals(
                "hu@example.com",
                dto.getEmail()
        );
    }

    @Test
    void userDTODefaultConstructorTest() {

        UserDTO dto = new UserDTO();

        assertNotNull(dto);
    }

    @Test
    void userDTOEmptyFieldsTest() {

        UserDTO dto = new UserDTO();

        assertNull(dto.getName());
        assertNull(dto.getEmail());
    }
}
