package com.example.TaskManagement.controller;

import com.example.TaskManagement.Controller.TaskController;
import com.example.TaskManagement.Service.TaskService;
import com.example.TaskManagement.dto.TaskRequestDTO;
import com.example.TaskManagement.dto.TaskResponseDTO;
import com.example.TaskManagement.dto.TaskSearchResponseDTO;
import com.example.TaskManagement.model.TaskPriority;
import com.example.TaskManagement.model.TaskStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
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

        // Create Task Request DTO
        LocalDate dueDate = LocalDate.now().plusDays(3);
        requestDTO = new TaskRequestDTO();

        requestDTO.setTitle("Complete Spring Boot Testing");
        requestDTO.setDescription("Learn Mockito and JUnit");
        requestDTO.setStatus(TaskStatus.PENDING);
        requestDTO.setPriority(TaskPriority.MEDIUM);
        requestDTO.setDueDate(dueDate);
        requestDTO.setUserId(1L);

        // Create Task Response DTO
        responseDTO = new TaskResponseDTO();

        responseDTO.setId(101L);
        responseDTO.setTitle("Complete Spring Boot Testing");
        responseDTO.setDescription("Learn Mockito and JUnit");
        responseDTO.setStatus(TaskStatus.PENDING);
        responseDTO.setPriority(TaskPriority.MEDIUM);
        responseDTO.setDueDate(dueDate);

        // Updated DTO structure
        responseDTO.setAssignedUserId(1L);
        responseDTO.setAssignedUserName("Hu");
    }

    // 1. Create Task
    @Test
    void createTaskTest() {

        when(taskService.createTask(requestDTO))
                .thenReturn(responseDTO);

        ResponseEntity<TaskResponseDTO> response =
                taskController.createTask(requestDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(101L, response.getBody().getId());
        assertEquals("Complete Spring Boot Testing",
                response.getBody().getTitle());
        assertEquals(1L, response.getBody().getAssignedUserId());
        assertEquals("Hu", response.getBody().getAssignedUserName());

        verify(taskService).createTask(requestDTO);
    }

    // 2. Get All Tasks
    @Test
    void getAllTasksTest() {

        when(taskService.getAllTasks())
                .thenReturn(List.of(responseDTO));

        ResponseEntity<List<TaskResponseDTO>> response =
                taskController.getAllTasks();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(1, response.getBody().size());
        assertEquals(101L, response.getBody().get(0).getId());

        verify(taskService).getAllTasks();
    }

    // 3. Get Task By ID
    @Test
    void getTaskByIdTest() {

        when(taskService.getTaskById(101L))
                .thenReturn(responseDTO);

        ResponseEntity<TaskResponseDTO> response =
                taskController.getTaskById(101L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(101L, response.getBody().getId());
        assertEquals("Complete Spring Boot Testing",
                response.getBody().getTitle());

        verify(taskService).getTaskById(101L);
    }

    // 4. Update Task
    @Test
    void updateTaskTest() {

        when(taskService.updateTask(101L, requestDTO))
                .thenReturn(responseDTO);

        ResponseEntity<TaskResponseDTO> response =
                taskController.updateTask(101L, requestDTO);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(101L, response.getBody().getId());
        assertEquals("Complete Spring Boot Testing",
                response.getBody().getTitle());

        verify(taskService).updateTask(101L, requestDTO);
    }

    // 5. Delete Task
    @Test
    void deleteTaskTest() {

        doNothing().when(taskService).deleteTask(101L);

        ResponseEntity<Void> response =
                taskController.deleteTask(101L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());

        verify(taskService).deleteTask(101L);
    }

    // 6. Get Tasks By Status - Tasks Exist
    @Test
    void getTasksByStatusWhenTasksExistTest() {

        TaskStatus status = TaskStatus.PENDING;

        when(taskService.getTasksByStatus(status))
                .thenReturn(List.of(responseDTO));

        ResponseEntity<TaskSearchResponseDTO> response =
                taskController.getTasksByStatus(status);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals("Tasks retrieved successfully",
                response.getBody().getMessage());

        assertEquals(1, response.getBody().getData().size());
        assertEquals(101L,
                response.getBody().getData().get(0).getId());

        verify(taskService).getTasksByStatus(status);
    }

    // 7. Get Tasks By Status - No Tasks
    @Test
    void getTasksByStatusWhenNoTasksTest() {

        TaskStatus status = TaskStatus.PENDING;

        when(taskService.getTasksByStatus(status))
                .thenReturn(List.of());

        ResponseEntity<TaskSearchResponseDTO> response =
                taskController.getTasksByStatus(status);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals("No tasks found with status " + status,
                response.getBody().getMessage());

        assertTrue(response.getBody().getData().isEmpty());

        verify(taskService).getTasksByStatus(status);
    }

    // 8. Get Tasks By Priority
    @Test
    void getTasksByPriorityTest() {

        TaskPriority priority = TaskPriority.MEDIUM;

        when(taskService.getTasksByPriority(priority))
                .thenReturn(List.of(responseDTO));

        ResponseEntity<List<TaskResponseDTO>> response =
                taskController.getTasksByPriority(priority);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(1, response.getBody().size());
        assertEquals(TaskPriority.MEDIUM,
                response.getBody().get(0).getPriority());

        verify(taskService).getTasksByPriority(priority);
    }

    // 9. Get Tasks By User
    @Test
    void getTasksByUserTest() {

        when(taskService.getTasksByUser(1L))
                .thenReturn(List.of(responseDTO));

        ResponseEntity<List<TaskResponseDTO>> response =
                taskController.getTasksByUser(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        assertEquals(1, response.getBody().size());
        assertEquals(101L, response.getBody().get(0).getId());
        assertEquals(1L,
                response.getBody().get(0).getAssignedUserId());

        verify(taskService).getTasksByUser(1L);
    }
}
