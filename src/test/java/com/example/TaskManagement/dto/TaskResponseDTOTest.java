
package com.example.TaskManagement.dto;

import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.TaskPriority;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class TaskResponseDTOTest {

    @Test
    void taskResponseDTOGettersAndSettersTest() {

        TaskResponseDTO dto = new TaskResponseDTO();

        dto.setId(1L);
        dto.setTitle("Complete Spring Boot Testing");
        dto.setDescription("Write unit tests for Task API");
        dto.setStatus(TaskStatus.values()[0]);
        dto.setPriority(TaskPriority.values()[0]);
        dto.setDueDate(LocalDate.of(2026, 12, 15));
        dto.setAssignedUserId(2L);
        dto.setAssignedUserName("Hu");

        assertEquals(1L, dto.getId());

        assertEquals(
                "Complete Spring Boot Testing",
                dto.getTitle()
        );

        assertEquals(
                "Write unit tests for Task API",
                dto.getDescription()
        );

        assertEquals(
                TaskStatus.values()[0],
                dto.getStatus()
        );

        assertEquals(
                TaskPriority.values()[0],
                dto.getPriority()
        );

        assertEquals(
                LocalDate.of(2026, 12, 15),
                dto.getDueDate()
        );

        assertEquals(2L, dto.getAssignedUserId());

        assertEquals(
                "Hu",
                dto.getAssignedUserName()
        );
    }

    @Test
    void taskResponseDTODefaultConstructorTest() {

        TaskResponseDTO dto = new TaskResponseDTO();

        assertNotNull(dto);
    }

    @Test
    void taskResponseDTOAssignedUserIdTest() {

        TaskResponseDTO dto = new TaskResponseDTO();

        dto.setAssignedUserId(2L);

        assertNotNull(dto.getAssignedUserId());

        assertEquals(
                2L,
                dto.getAssignedUserId()
        );
    }

    @Test
    void taskResponseDTOAssignedUserNameTest() {

        TaskResponseDTO dto = new TaskResponseDTO();

        dto.setAssignedUserName("Hu");

        assertNotNull(dto.getAssignedUserName());

        assertEquals(
                "Hu",
                dto.getAssignedUserName()
        );
    }
}
