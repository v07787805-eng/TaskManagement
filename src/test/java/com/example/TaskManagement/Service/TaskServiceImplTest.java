package com.example.TaskManagement.Service;

import com.example.TaskManagement.Exception.ResourceNotFoundException;
import com.example.TaskManagement.Repository.TaskRepository;
import com.example.TaskManagement.Repository.UserRepository;
import com.example.TaskManagement.dto.TaskRequestDTO;
import com.example.TaskManagement.dto.TaskResponseDTO;
import com.example.TaskManagement.model.Task;
import com.example.TaskManagement.model.TaskPriority;
import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock private TaskRepository taskRepository;
    @Mock private UserRepository userRepository;
    @InjectMocks private TaskServiceImpl taskService;

    private TaskRequestDTO request() {
        TaskRequestDTO dto = new TaskRequestDTO();
        dto.setTitle("Write unit tests");
        dto.setDescription("Test task service");
        dto.setStatus(TaskStatus.PENDING);
        dto.setPriority(TaskPriority.HIGH);
        dto.setDueDate(LocalDate.now().plusDays(5));
        dto.setUserId(1L);
        return dto;
    }

    private User user() {
        User user = new User("Hu", "hu@example.com");
        user.setId(1L);
        return user;
    }

    private Task task() {
        Task task = new Task("Write unit tests", "Test task service",
                TaskStatus.PENDING, TaskPriority.HIGH, LocalDate.now().plusDays(5));
        task.setId(10L);
        task.setAssignedUser(user());
        return task;
    }

    @Test
    void createTask_success() {
        TaskRequestDTO dto = request();
        User user = user();
        Task saved = task();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(taskRepository.save(any(Task.class))).thenReturn(saved);

        TaskResponseDTO result = taskService.createTask(dto);

        assertEquals(10L, result.getId());
        assertEquals("Write unit tests", result.getTitle());
        assertEquals(TaskStatus.PENDING, result.getStatus());
        assertEquals(1L, result.getAssignedUser().getId());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void createTask_userNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.createTask(request()));
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void getAllTasks_returnsTasks() {
        when(taskRepository.findAll()).thenReturn(List.of(task()));
        List<TaskResponseDTO> result = taskService.getAllTasks();
        assertEquals(1, result.size());
        assertEquals("Write unit tests", result.get(0).getTitle());
    }

    @Test
    void getTaskById_success() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task()));
        assertEquals(10L, taskService.getTaskById(10L).getId());
    }

    @Test
    void getTaskById_notFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.getTaskById(99L));
    }

    @Test
    void updateTask_success() {
        Task existing = task();
        User assigned = user();
        when(taskRepository.findById(10L)).thenReturn(Optional.of(existing));
        when(userRepository.findById(1L)).thenReturn(Optional.of(assigned));
        when(taskRepository.save(existing)).thenReturn(existing);

        TaskRequestDTO dto = request();
        dto.setTitle("Updated title");
        dto.setStatus(TaskStatus.IN_PROGRESS);

        TaskResponseDTO result = taskService.updateTask(10L, dto);

        assertEquals("Updated title", result.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        verify(taskRepository).save(existing);
    }

    @Test
    void updateTask_taskNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.updateTask(99L, request()));
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void updateTask_assignedUserNotFound() {
        when(taskRepository.findById(10L)).thenReturn(Optional.of(task()));
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.updateTask(10L, request()));
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void deleteTask_success() {
        Task existing = task();
        when(taskRepository.findById(10L)).thenReturn(Optional.of(existing));
        taskService.deleteTask(10L);
        verify(taskRepository).delete(existing);
    }

    @Test
    void deleteTask_notFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.deleteTask(99L));
        verify(taskRepository, never()).delete(any(Task.class));
    }

    @Test
    void getTasksByStatus_returnsMatchingTasks() {
        when(taskRepository.findByStatus(TaskStatus.PENDING)).thenReturn(List.of(task()));
        assertEquals(1, taskService.getTasksByStatus(TaskStatus.PENDING).size());
        verify(taskRepository).findByStatus(TaskStatus.PENDING);
    }

    @Test
    void getTasksByPriority_returnsMatchingTasks() {
        when(taskRepository.findByPriority(TaskPriority.HIGH)).thenReturn(List.of(task()));
        assertEquals(1, taskService.getTasksByPriority(TaskPriority.HIGH).size());
        verify(taskRepository).findByPriority(TaskPriority.HIGH);
    }

    @Test
    void getTasksByUser_success() {
        when(userRepository.existsById(1L)).thenReturn(true);
        when(taskRepository.findByAssignedUser_Id(1L)).thenReturn(List.of(task()));
        assertEquals(1, taskService.getTasksByUser(1L).size());
    }

    @Test
    void getTasksByUser_userNotFound() {
        when(userRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class,
                () -> taskService.getTasksByUser(99L));
        verify(taskRepository, never()).findByAssignedUser_Id(99L);
    }
}

