
package com.example.TaskManagement.Repository;

import com.example.TaskManagement.model.Task;
import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.TaskPriority;
import com.example.TaskManagement.model.User;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import(TaskRepositoryIntegrationTest.TestCacheConfiguration.class)
class TaskRepositoryIntegrationTest {

    @TestConfiguration
    static class TestCacheConfiguration {

        @Bean
        CacheManager cacheManager() {
            return new ConcurrentMapCacheManager();
        }
    }

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;

    private User saveUser() {
        User user = new User("Hu", "hu@example.com");
        return userRepository.save(user);
    }

    private Task saveTask(
            String title,
            TaskStatus status,
            TaskPriority priority,
            User user
    ) {
        Task task = new Task(
                title,
                "Test description",
                status,
                priority,
                LocalDate.now()
        );

        task.setAssignedUser(user);

        return taskRepository.save(task);
    }

    @Test
    void saveTask_success() {
        User user = saveUser();

        Task task = saveTask(
                "Task One",
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                user
        );

        assertNotNull(task.getId());
        assertEquals("Task One", task.getTitle());
        assertEquals(TaskPriority.HIGH, task.getPriority());
    }

    @Test
    void findByStatus_success() {
        User user = saveUser();

        saveTask(
                "Pending Task",
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                user
        );

        List<Task> result =
                taskRepository.findByStatus(TaskStatus.PENDING);

        assertEquals(1, result.size());
        assertEquals("Pending Task", result.get(0).getTitle());
    }

    @Test
    void findByPriority_success() {
        User user = saveUser();

        saveTask(
                "High Priority Task",
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                user
        );

        List<Task> result =
                taskRepository.findByPriority(TaskPriority.HIGH);

        assertEquals(1, result.size());
        assertEquals("High Priority Task", result.get(0).getTitle());
    }

    @Test
    void findByAssignedUserId_success() {
        User user = saveUser();

        saveTask(
                "User Task",
                TaskStatus.PENDING,
                TaskPriority.MEDIUM,
                user
        );

        List<Task> result =
                taskRepository.findByAssignedUser_Id(user.getId());

        assertEquals(1, result.size());
        assertEquals("User Task", result.get(0).getTitle());
    }

    @Test
    void existsByTitleAndAssignedUserId_true() {
        User user = saveUser();

        saveTask(
                "Existing Task",
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                user
        );

        assertTrue(
                taskRepository.existsByTitleAndAssignedUser_Id(
                        "Existing Task",
                        user.getId()
                )
        );
    }

    @Test
    void existsByTitleAndAssignedUserId_false() {
        User user = saveUser();

        assertFalse(
                taskRepository.existsByTitleAndAssignedUser_Id(
                        "Unknown Task",
                        user.getId()
                )
        );
    }

    @Test
    void existsByTitleAndAssignedUserIdAndIdNot_true() {
        User user = saveUser();

        Task task1 = saveTask(
                "Task One",
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                user
        );

        saveTask(
                "Task Two",
                TaskStatus.PENDING,
                TaskPriority.MEDIUM,
                user
        );

        assertTrue(
                taskRepository.existsByTitleAndAssignedUser_IdAndIdNot(
                        "Task Two",
                        user.getId(),
                        task1.getId()
                )
        );
    }

    @Test
    void existsByTitleAndAssignedUserIdAndIdNot_false() {
        User user = saveUser();

        Task task = saveTask(
                "Task One",
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                user
        );

        assertFalse(
                taskRepository.existsByTitleAndAssignedUser_IdAndIdNot(
                        "Task One",
                        user.getId(),
                        task.getId()
                )
        );
    }

    @Test
    void findById_success() {
        User user = saveUser();

        Task task = saveTask(
                "Task One",
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                user
        );

        Task result = taskRepository.findById(task.getId())
                .orElseThrow();

        assertEquals("Task One", result.getTitle());
    }

    @Test
    void deleteTask_success() {
        User user = saveUser();

        Task task = saveTask(
                "Task One",
                TaskStatus.PENDING,
                TaskPriority.HIGH,
                user
        );

        taskRepository.deleteById(task.getId());

        assertFalse(taskRepository.existsById(task.getId()));
    }
}
