
package com.example.TaskManagement.Repository;

import com.example.TaskManagement.model.Task;
import com.example.TaskManagement.model.User;
import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.TaskPriority;

import org.junit.jupiter.api.Test;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    // Helper method to create a user
    private User createUser() {

        User user = new User();

        user.setName("Hu");
        user.setEmail("hu@example.com");

        return userRepository.save(user);
    }

    // Helper method to create a task
    private Task createTask(User user) {

        Task task = new Task();

        task.setTitle("Complete Spring Boot Testing");
        task.setDescription("Write repository unit tests");
        task.setStatus(TaskStatus.values()[0]);
        task.setPriority(TaskPriority.values()[0]);
        task.setDueDate(LocalDate.of(2027, 12, 15));
        task.setAssignedUser(user);

        return taskRepository.save(task);
    }

    // Test saving a task
    @Test
    void saveTaskTest() {

        User user = createUser();

        Task task = createTask(user);

        assertNotNull(task.getId());

        assertEquals(
                "Complete Spring Boot Testing",
                task.getTitle()
        );

        assertEquals(
                user.getId(),
                task.getAssignedUser().getId()
        );
    }

    // Test finding task by ID
    @Test
    void findTaskByIdTest() {

        User user = createUser();

        Task savedTask = createTask(user);

        Optional<Task> result =
                taskRepository.findById(savedTask.getId());

        assertTrue(result.isPresent());

        assertEquals(
                savedTask.getId(),
                result.get().getId()
        );

        assertEquals(
                "Complete Spring Boot Testing",
                result.get().getTitle()
        );
    }

    // Test retrieving all tasks
    @Test
    void findAllTasksTest() {

        long beforeCount = taskRepository.count();

        User user = createUser();

        createTask(user);

        List<Task> tasks =
                taskRepository.findAll();

        assertEquals(
                beforeCount + 1,
                tasks.size()
        );
    }

    // Test deleting a task
    @Test
    void deleteTaskTest() {

        User user = createUser();

        Task task = createTask(user);

        Long taskId = task.getId();

        taskRepository.deleteById(taskId);

        Optional<Task> result =
                taskRepository.findById(taskId);

        assertTrue(result.isEmpty());
    }

    // Test finding tasks by status
    @Test
    void findTasksByStatusTest() {

        User user = createUser();

        Task task = createTask(user);

        List<Task> tasks =
                taskRepository.findByStatus(task.getStatus());

        assertTrue(
                tasks.stream()
                        .anyMatch(t -> t.getId().equals(task.getId()))
        );
    }

    // Test finding tasks by priority
    @Test
    void findTasksByPriorityTest() {

        User user = createUser();

        Task task = createTask(user);

        List<Task> tasks =
                taskRepository.findByPriority(task.getPriority());

        assertEquals(1, tasks.size());

        assertEquals(
                task.getPriority(),
                tasks.get(0).getPriority()
        );

        assertEquals(
                task.getId(),
                tasks.get(0).getId()
        );
    }
}
