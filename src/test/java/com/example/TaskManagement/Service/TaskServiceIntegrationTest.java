
package com.example.TaskManagement.Service;

import com.example.TaskManagement.Exception.DuplicateResourceException;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class TaskServiceIntegrationTest {

    @Autowired
    private TaskServiceImpl taskService;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    // Helper method to save a user
    private User saveUser(String email) {

        User user = new User("Hu", email);

        return userRepository.save(user);
    }

    // Helper method to create TaskRequestDTO
    private TaskRequestDTO taskRequest(String title, Long userId) {

        TaskRequestDTO dto = new TaskRequestDTO();

        dto.setTitle(title);
        dto.setDescription("Integration test task");
        dto.setStatus(TaskStatus.PENDING);
        dto.setPriority(TaskPriority.HIGH);
        dto.setDueDate(LocalDate.now().plusDays(5));
        dto.setUserId(userId);

        return dto;
    }

    // Helper method to save a task directly in the database
    private Task saveTask(
            String title,
            User user,
            TaskStatus status) {

        Task task = new Task(
                title,
                "Integration test task",
                status,
                TaskPriority.HIGH,
                LocalDate.now().plusDays(5)
        );

        task.setAssignedUser(user);

        return taskRepository.save(task);
    }

    // 1. Test creating task successfully
    @Test
    @Transactional
    void createTask_success() {

        User user = saveUser("create@example.com");

        TaskRequestDTO request = taskRequest(
                "Write integration tests",
                user.getId()
        );

        TaskResponseDTO result = taskService.createTask(request);

        assertNotNull(result.getId());
        assertEquals("Write integration tests", result.getTitle());
        assertEquals(TaskStatus.PENDING, result.getStatus());
        assertEquals(user.getId(), result.getAssignedUserId());
        assertEquals("Hu", result.getAssignedUserName());

        Task savedTask = taskRepository
                .findById(result.getId())
                .orElseThrow();

        assertEquals("Write integration tests", savedTask.getTitle());
    }

    // 2. Test creating task when user does not exist
    @Test
    @Transactional
    void createTask_userNotFound() {

        TaskRequestDTO request = taskRequest(
                "Write integration tests",
                999L
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.createTask(request)
        );
    }

    // 3. Test creating task with duplicate title for same user
    @Test
    @Transactional
    void createTask_duplicateTitleForSameUser() {

        User user = saveUser("duplicate@example.com");

        saveTask(
                "Duplicate task",
                user,
                TaskStatus.PENDING
        );

        TaskRequestDTO request = taskRequest(
                "Duplicate task",
                user.getId()
        );

        assertThrows(
                DuplicateResourceException.class,
                () -> taskService.createTask(request)
        );
    }

    // 4. Test retrieving all tasks
    @Test
    @Transactional
    void getAllTasks_success() {

        User user = saveUser("getall@example.com");

        saveTask("Task One", user, TaskStatus.PENDING);
        saveTask("Task Two", user, TaskStatus.IN_PROGRESS);

        List<TaskResponseDTO> result = taskService.getAllTasks();

        assertEquals(2, result.size());

        assertTrue(
                result.stream()
                        .anyMatch(task -> task.getTitle().equals("Task One"))
        );

        assertTrue(
                result.stream()
                        .anyMatch(task -> task.getTitle().equals("Task Two"))
        );
    }

    // 5. Test retrieving task by ID
    @Test
    @Transactional
    void getTaskById_success() {

        User user = saveUser("getbyid@example.com");

        Task savedTask = saveTask(
                "Find task",
                user,
                TaskStatus.PENDING
        );

        TaskResponseDTO result =
                taskService.getTaskById(savedTask.getId());

        assertEquals(savedTask.getId(), result.getId());
        assertEquals("Find task", result.getTitle());
        assertEquals(user.getId(), result.getAssignedUserId());
        assertEquals("Hu", result.getAssignedUserName());
    }

    // 6. Test retrieving task when task does not exist
    @Test
    @Transactional
    void getTaskById_notFound() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTaskById(999L)
        );
    }

    // 7. Test updating task successfully
    @Test
    @Transactional
    void updateTask_success() {

        User user = saveUser("update@example.com");

        Task savedTask = saveTask(
                "Old task title",
                user,
                TaskStatus.PENDING
        );

        TaskRequestDTO request = taskRequest(
                "Updated task title",
                user.getId()
        );

        request.setStatus(TaskStatus.IN_PROGRESS);
        request.setDescription("Updated description");

        TaskResponseDTO result =
                taskService.updateTask(savedTask.getId(), request);

        assertEquals("Updated task title", result.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, result.getStatus());
        assertEquals("Hu", result.getAssignedUserName());

        Task updatedTask = taskRepository
                .findById(savedTask.getId())
                .orElseThrow();

        assertEquals("Updated task title", updatedTask.getTitle());
        assertEquals(TaskStatus.IN_PROGRESS, updatedTask.getStatus());
        assertEquals("Updated description", updatedTask.getDescription());
    }

    // 8. Test updating task when task does not exist
    @Test
    @Transactional
    void updateTask_taskNotFound() {

        User user = saveUser("update-notfound@example.com");

        TaskRequestDTO request = taskRequest(
                "Updated task",
                user.getId()
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(999L, request)
        );
    }

    // 9. Test deleting task successfully
    @Test
    @Transactional
    void deleteTask_success() {

        User user = saveUser("delete@example.com");

        Task savedTask = saveTask(
                "Task to delete",
                user,
                TaskStatus.PENDING
        );

        Long taskId = savedTask.getId();

        taskService.deleteTask(taskId);

        assertFalse(taskRepository.existsById(taskId));
    }

    // 10. Test deleting task when task does not exist
    @Test
    @Transactional
    void deleteTask_notFound() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.deleteTask(999L)
        );
    }

    // 11. Test retrieving tasks by status
    @Test
    @Transactional
    void getTasksByStatus_success() {

        User user = saveUser("status@example.com");

        saveTask("Pending task", user, TaskStatus.PENDING);
        saveTask("In progress task", user, TaskStatus.IN_PROGRESS);

        List<TaskResponseDTO> result =
                taskService.getTasksByStatus(TaskStatus.PENDING);

        assertEquals(1, result.size());

        assertEquals("Pending task", result.get(0).getTitle());
        assertEquals(TaskStatus.PENDING, result.get(0).getStatus());
    }

    // 12. Test retrieving tasks by user
    @Test
    @Transactional
    void getTasksByUser_success() {

        User user = saveUser("tasksbyuser@example.com");

        saveTask("User task One", user, TaskStatus.PENDING);
        saveTask("User task Two", user, TaskStatus.IN_PROGRESS);

        List<TaskResponseDTO> result =
                taskService.getTasksByUser(user.getId());

        assertEquals(2, result.size());

        assertTrue(
                result.stream()
                        .allMatch(task ->
                                task.getAssignedUserId().equals(user.getId()))
        );

        assertTrue(
                result.stream()
                        .allMatch(task ->
                                task.getAssignedUserName().equals("Hu"))
        );
    }

    // 13. Test updating task with duplicate title for same user
    @Test
    @Transactional
    void updateTask_duplicateTitleForSameUser() {

        User user = saveUser("update-duplicate@example.com");

        Task task1 = saveTask(
                "Task One",
                user,
                TaskStatus.PENDING
        );

        saveTask(
                "Task Two",
                user,
                TaskStatus.PENDING
        );

        TaskRequestDTO request = taskRequest(
                "Task Two",
                user.getId()
        );

        assertThrows(
                DuplicateResourceException.class,
                () -> taskService.updateTask(task1.getId(), request)
        );
    }

    // 14. Test updating task when assigned user does not exist
    @Test
    @Transactional
    void updateTask_assignedUserNotFound() {

        User user = saveUser("assigned-notfound@example.com");

        Task savedTask = saveTask(
                "Existing task",
                user,
                TaskStatus.PENDING
        );

        TaskRequestDTO request = taskRequest(
                "Updated task",
                999L
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.updateTask(savedTask.getId(), request)
        );
    }

    // 15. Test retrieving tasks when user does not exist
    @Test
    @Transactional
    void getTasksByUser_userNotFound() {

        assertThrows(
                ResourceNotFoundException.class,
                () -> taskService.getTasksByUser(999L)
        );
    }
    @Test
    @Transactional
    void getTasksByPriority_success() {

        User user = saveUser("priority@example.com");

        TaskRequestDTO request = taskRequest("High Priority Task", user.getId());
        request.setPriority(TaskPriority.HIGH);

        taskService.createTask(request);

        List<TaskResponseDTO> result =
                taskService.getTasksByPriority(TaskPriority.HIGH);

        assertEquals(1, result.size());
        assertEquals("High Priority Task", result.get(0).getTitle());
    }
}
