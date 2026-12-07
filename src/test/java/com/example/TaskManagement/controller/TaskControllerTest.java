package com.example.TaskManagement.controller;


import com.example.TaskManagement.Controller.TaskController;
import com.example.TaskManagement.Service.TaskService;
import com.example.TaskManagement.dto.TaskRequestDTO;
import com.example.TaskManagement.dto.TaskResponseDTO;
import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.TaskPriority;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskControllerTest {

    @Mock
    private TaskService taskService;

    @InjectMocks
    private TaskController taskController;

    private TaskRequestDTO requestDTO;
    private TaskResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestDTO = new TaskRequestDTO();
        responseDTO = new TaskResponseDTO();
    }

    @Test
    void createTaskTest() {

        when(taskService.createTask(requestDTO))
                .thenReturn(responseDTO);

        var response =
                taskController.createTask(requestDTO);

        assertEquals(
                HttpStatus.CREATED,
                response.getStatusCode()
        );

        assertSame(responseDTO, response.getBody());
    }

    @Test
    void getAllTasksTest() {

        when(taskService.getAllTasks())
                .thenReturn(List.of(responseDTO));

        var response = taskController.getAllTasks();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getTaskByIdTest() {

        when(taskService.getTaskById(1L))
                .thenReturn(responseDTO);

        var response =
                taskController.getTaskById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(responseDTO, response.getBody());
    }

    @Test
    void updateTaskTest() {

        when(taskService.updateTask(1L, requestDTO))
                .thenReturn(responseDTO);

        var response =
                taskController.updateTask(1L, requestDTO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(responseDTO, response.getBody());
    }

    @Test
    void deleteTaskTest() {

        doNothing().when(taskService).deleteTask(1L);

        var response = taskController.deleteTask(1L);

        assertEquals(
                HttpStatus.NO_CONTENT,
                response.getStatusCode()
        );

        verify(taskService).deleteTask(1L);
    }

    @Test
    void getTasksByStatusWhenTasksExistTest() {

        TaskStatus status = TaskStatus.values()[0];

        when(taskService.getTasksByStatus(status))
                .thenReturn(List.of(responseDTO));

        var response =
                taskController.getTasksByStatus(status);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(
                "Tasks retrieved successfully",
                response.getBody().getMessage()
        );
    }

    @Test
    void getTasksByStatusWhenNoTasksTest() {

        TaskStatus status = TaskStatus.values()[0];

        when(taskService.getTasksByStatus(status))
                .thenReturn(List.of());

        var response =
                taskController.getTasksByStatus(status);

        assertEquals(
                HttpStatus.OK,
                response.getStatusCode()
        );

        assertEquals(
                "No tasks found with status " + status,
                response.getBody().getMessage()
        );

        assertTrue(
                response.getBody().getData().isEmpty()
        );
    }

    @Test
    void getTasksByPriorityTest() {

        TaskPriority priority = TaskPriority.values()[0];

        when(taskService.getTasksByPriority(priority))
                .thenReturn(List.of(responseDTO));

        var response =
                taskController.getTasksByPriority(priority);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void getTasksByUserTest() {

        when(taskService.getTasksByUser(1L))
                .thenReturn(List.of(responseDTO));

        var response =
                taskController.getTasksByUser(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }
}
