
package com.example.TaskManagement.Repository;

import com.example.TaskManagement.model.Task;
import com.example.TaskManagement.model.User;
import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.TaskPriority;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskRepositoryUnitTest {

    @Mock
    private TaskRepository taskRepository;

    private User user;
    private Task task;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setId(1L);
        user.setName("Hu");
        user.setEmail("hu@example.com");

        task = new Task();
        task.setId(1L);
        task.setTitle("Complete Spring Boot Testing");
        task.setDescription("Write repository unit tests");
        task.setStatus(TaskStatus.values()[0]);
        task.setPriority(TaskPriority.values()[0]);
        task.setDueDate(LocalDate.of(2027, 12, 15));
        task.setAssignedUser(user);
    }

    // Test saving a task
    @Test
    void saveTaskTest() {

        when(taskRepository.save(any(Task.class)))
                .thenReturn(task);

        Task result = taskRepository.save(task);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals(
                "Complete Spring Boot Testing",
                result.getTitle()
        );

        verify(taskRepository).save(task);
    }

    // Test finding task by ID
    @Test
    void findTaskByIdTest() {

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        Optional<Task> result =
                taskRepository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals(
                "Complete Spring Boot Testing",
                result.get().getTitle()
        );

        verify(taskRepository).findById(1L);
    }

    // Test finding task by ID when not found
    @Test
    void findTaskByIdNotFoundTest() {

        when(taskRepository.findById(2L))
                .thenReturn(Optional.empty());

        Optional<Task> result =
                taskRepository.findById(2L);

        assertTrue(result.isEmpty());

        verify(taskRepository).findById(2L);
    }

    // Test retrieving all tasks
    @Test
    void findAllTasksTest() {

        when(taskRepository.findAll())
                .thenReturn(List.of(task));

        List<Task> result =
                taskRepository.findAll();

        assertEquals(1, result.size());
        assertEquals(
                "Complete Spring Boot Testing",
                result.get(0).getTitle()
        );

        verify(taskRepository).findAll();
    }

    // Test retrieving all tasks when empty
    @Test
    void findAllTasksEmptyTest() {

        when(taskRepository.findAll())
                .thenReturn(List.of());

        List<Task> result =
                taskRepository.findAll();

        assertTrue(result.isEmpty());

        verify(taskRepository).findAll();
    }

    // Test deleting a task
    @Test
    void deleteTaskTest() {

        doNothing().when(taskRepository).deleteById(1L);

        taskRepository.deleteById(1L);

        verify(taskRepository).deleteById(1L);
    }

    // Test finding tasks by status
    @Test
    void findTasksByStatusTest() {

        when(taskRepository.findByStatus(task.getStatus()))
                .thenReturn(List.of(task));

        List<Task> result =
                taskRepository.findByStatus(task.getStatus());

        assertEquals(1, result.size());
        assertEquals(task.getStatus(), result.get(0).getStatus());

        verify(taskRepository)
                .findByStatus(task.getStatus());
    }

    // Test finding tasks by priority
    @Test
    void findTasksByPriorityTest() {

        when(taskRepository.findByPriority(task.getPriority()))
                .thenReturn(List.of(task));

        List<Task> result =
                taskRepository.findByPriority(task.getPriority());

        assertEquals(1, result.size());
        assertEquals(task.getPriority(), result.get(0).getPriority());
        assertEquals(task.getId(), result.get(0).getId());

        verify(taskRepository)
                .findByPriority(task.getPriority());
    }
}
