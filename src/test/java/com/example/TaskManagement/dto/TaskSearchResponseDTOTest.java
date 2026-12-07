package com.example.TaskManagement.dto;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TaskSearchResponseDTOTest {

    @Test
    void testNoArgsConstructor() {

        TaskSearchResponseDTO dto =
                new TaskSearchResponseDTO();

        assertNotNull(dto);
    }

    @Test
    void testAllArgsConstructor() {

        List<TaskResponseDTO> tasks = new ArrayList<>();

        TaskSearchResponseDTO dto =
                new TaskSearchResponseDTO(
                        "Tasks fetched successfully",
                        200,
                        tasks
                );

        assertEquals(
                "Tasks fetched successfully",
                dto.getMessage()
        );

        assertEquals(200, dto.getStatus());

        assertEquals(tasks, dto.getData());
    }

    @Test
    void testGettersAndSetters() {

        TaskSearchResponseDTO dto =
                new TaskSearchResponseDTO();

        List<TaskResponseDTO> tasks = new ArrayList<>();

        dto.setMessage("Success");
        dto.setStatus(200);
        dto.setData(tasks);

        assertEquals("Success", dto.getMessage());

        assertEquals(200, dto.getStatus());

        assertEquals(tasks, dto.getData());
    }

    @Test
    void testSetData() {

        TaskSearchResponseDTO dto =
                new TaskSearchResponseDTO();

        List<TaskResponseDTO> tasks = new ArrayList<>();

        dto.setData(tasks);

        assertNotNull(dto.getData());

        assertTrue(dto.getData().isEmpty());
    }
}
