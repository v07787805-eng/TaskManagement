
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
import com.example.TaskManagement.Exception.DuplicateResourceException;

import com.example.TaskManagement.Exception.DuplicateResourceException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;
import org.mockito.ArgumentCaptor;
@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    // Helper method to create TaskRequestDTO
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

    // Helper method to create User
    private User user() {

        User user = new User("Hu", "hu@example.com");

        user.setId(1L);

        return user;
    }

    // Helper method to create Task
    private Task task() {

        Task task = new Task(
                "Write unit tests",
                "Test task service",
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                LocalDate.now().plusDays(5)
        );

        task.setId(10L);
        task.setAssignedUser(user());

        return task;
    }

    // Test creating a task successfully
    @Test
    void createTask_success() {

        TaskRequestDTO dto = request();

        User user = user();

        Task saved = task();

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(taskRepository.save(any(Task.class)))
                .thenReturn(saved);

        TaskResponseDTO result = taskService.createTask(dto);

        assertEquals(10L, result.getId());

        assertEquals(
                "Write unit tests",
                result.getTitle()
        );

        assertEquals(
                TaskStatus.PENDING,
                result.getStatus()
        );

        assertEquals(
                1L,
                result.getAssignedUserId()
        );

        assertEquals(
                "Hu",
                result.getAssignedUserName()
        );

        // Capture the Task object passed to save()
        ArgumentCaptor<Task> taskCaptor =
                ArgumentCaptor.forClass(Task.class);

        verify(taskRepository).save(taskCaptor.capture());

        // Retrieve the captured Task
        Task capturedTask = taskCaptor.getValue();

        // Verify assigned user
        assertNotNull(capturedTask.getAssignedUser());

        assertEquals(
                1L,
                capturedTask.getAssignedUser().getId()
        );
    }

    // Test creating task when user does not exist
    @Test
    void createTask_userNotFound() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.createTask(request())
        );

        verify(taskRepository, never())
                .save(any(Task.class));
    }

    // Test retrieving all tasks
    @Test
    void getAllTasks_returnsTasks() {

        when(taskRepository.findAll())
                .thenReturn(List.of(task()));

        List<TaskResponseDTO> result =
                taskService.getAllTasks();

        assertEquals(1, result.size());

        assertEquals(
                "Write unit tests",
                result.get(0).getTitle()
        );

        assertEquals(
                1L,
                result.get(0).getAssignedUserId()
        );

        assertEquals(
                "Hu",
                result.get(0).getAssignedUserName()
        );
    }

    // Test retrieving task by ID
    @Test
    void getTaskById_success() {

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(task()));

        TaskResponseDTO result =
                taskService.getTaskById(10L);

        assertEquals(10L, result.getId());

        assertEquals(
                "Write unit tests",
                result.getTitle()
        );
    }

    // Test retrieving task by ID when task does not exist
    @Test
    void getTaskById_notFound() {

        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTaskById(99L)
        );
    }


    // Test updating task successfully
    @Test
    void updateTask_success() {

        Task existing = task();

        User assigned = user();
        assigned.setId(2L);

        // Existing task is assigned to user 1
        existing.setAssignedUser(user());

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(existing));

        // Update assigns user 2
        when(userRepository.findById(2L))
                .thenReturn(Optional.of(assigned));

        when(taskRepository.save(existing))
                .thenReturn(existing);

        TaskRequestDTO dto = request();

        dto.setTitle("Updated title");
        dto.setStatus(TaskStatus.IN_PROGRESS);
        dto.setPriority(TaskPriority.LOW);

        // Change assigned user ID
        dto.setUserId(2L);

        TaskResponseDTO result =
                taskService.updateTask(10L, dto);

        assertEquals(
                "Updated title",
                result.getTitle()
        );

        assertEquals(
                TaskStatus.IN_PROGRESS,
                result.getStatus()
        );

        assertEquals(
                TaskPriority.LOW,
                result.getPriority()
        );

        // Verify user was updated
        assertEquals(
                2L,
                result.getAssignedUserId()
        );

        assertEquals(
                "Hu",
                result.getAssignedUserName()
        );

        verify(taskRepository).save(existing);
    }

    // Test updating task when task does not exist
    @Test
    void updateTask_taskNotFound() {

        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(99L, request())
        );

        verify(taskRepository, never())
                .save(any(Task.class));
    }

    // Test updating task when assigned user does not exist
    @Test
    void updateTask_assignedUserNotFound() {

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(task()));

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(10L, request())
        );

        verify(taskRepository, never())
                .save(any(Task.class));
    }

    // Test deleting task successfully
    @Test
    void deleteTask_success() {

        Task existing = task();

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(existing));

        taskService.deleteTask(10L);

        verify(taskRepository).delete(existing);
    }

    // Test deleting task when task does not exist
    @Test
    void deleteTask_notFound() {

        when(taskRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.deleteTask(99L)
        );

        verify(taskRepository, never())
                .delete(any(Task.class));
    }

    // Test retrieving tasks by status
    @Test
    void getTasksByStatus_returnsMatchingTasks() {

        when(taskRepository.findByStatus(TaskStatus.PENDING))
                .thenReturn(List.of(task()));

        List<TaskResponseDTO> result =
                taskService.getTasksByStatus(TaskStatus.PENDING);

        assertEquals(1, result.size());

        assertEquals(
                TaskStatus.PENDING,
                result.get(0).getStatus()
        );

        verify(taskRepository)
                .findByStatus(TaskStatus.PENDING);
    }

    // Test retrieving tasks by priority
    @Test
    void getTasksByPriority_returnsMatchingTasks() {

        when(taskRepository.findByPriority(TaskPriority.HIGH))
                .thenReturn(List.of(task()));

        List<TaskResponseDTO> result =
                taskService.getTasksByPriority(TaskPriority.HIGH);

        assertEquals(1, result.size());

        assertEquals(
                TaskPriority.HIGH,
                result.get(0).getPriority()
        );

        verify(taskRepository)
                .findByPriority(TaskPriority.HIGH);
    }

    // Test retrieving tasks by user successfully
    @Test
    void getTasksByUser_success() {

        when(userRepository.existsById(1L))
                .thenReturn(true);

        when(taskRepository.findByAssignedUser_Id(1L))
                .thenReturn(List.of(task()));

        List<TaskResponseDTO> result =
                taskService.getTasksByUser(1L);

        assertEquals(1, result.size());

        assertEquals(
                1L,
                result.get(0).getAssignedUserId()
        );

        assertEquals(
                "Hu",
                result.get(0).getAssignedUserName()
        );
    }

    // Test retrieving tasks when user does not exist
    @Test
    void getTasksByUser_userNotFound() {

        when(userRepository.existsById(99L))
                .thenReturn(false);

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTasksByUser(99L)
        );

        verify(taskRepository, never())
                .findByAssignedUser_Id(99L);
    }


    @Test
    void createTask_duplicateTitleForSameUser() {

        TaskRequestDTO dto = request();

        when(taskRepository.existsByTitleAndAssignedUser_Id(
                dto.getTitle(),
                dto.getUserId()))
                .thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> taskService.createTask(dto)
        );

        assertEquals(
                "Task already exists for this user",
                exception.getMessage()
        );

        verify(userRepository, never()).findById(anyLong());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void updateTask_duplicateTitleForSameUser() {

        Task existingTask = task();
        User assignedUser = user();
        TaskRequestDTO dto = request();

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(existingTask));

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(assignedUser));

        when(taskRepository.existsByTitleAndAssignedUser_IdAndIdNot(
                dto.getTitle(),
                dto.getUserId(),
                10L))
                .thenReturn(true);

        DuplicateResourceException exception = assertThrows(
                DuplicateResourceException.class,
                () -> taskService.updateTask(10L, dto)
        );

        assertEquals(
                "Task already exists for this user",
                exception.getMessage()
        );

        verify(taskRepository, never()).save(any(Task.class));
    }


    @Test
    void getTaskById_taskWithoutAssignedUser() {

        Task task = task();
        task.setAssignedUser(null);

        when(taskRepository.findById(10L))
                .thenReturn(Optional.of(task));

        TaskResponseDTO response =
                taskService.getTaskById(10L);

        assertNotNull(response);
        assertEquals(10L, response.getId());
        assertNull(response.getAssignedUserId());
        assertNull(response.getAssignedUserName());
    }


}
