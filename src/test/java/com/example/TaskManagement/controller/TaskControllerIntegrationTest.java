
package com.example.TaskManagement.controller;

import com.example.TaskManagement.Repository.TaskRepository;
import com.example.TaskManagement.Repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private UserRepository userRepository;


    // Helper method: Create a user for task assignment
    private Long createTestUser(String email) throws Exception {

        String requestBody = """
                {
                    "name": "Hu",
                    "email": "%s"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        return userRepository.findByEmail(email)
                .orElseThrow()
                .getId();
    }


    // Helper method: Create a task request JSON
    private String createTaskRequest(
            String title,
            String description,
            String taskStatus,
            String priority,
            LocalDate dueDate,
            Long userId) {

        return """
                {
                    "title": "%s",
                    "description": "%s",
                    "status": "%s",
                    "priority": "%s",
                    "dueDate": "%s",
                    "userId": %d
                }
                """.formatted(
                title,
                description,
                taskStatus,
                priority,
                dueDate,
                userId
        );
    }


    // Helper method: Create a task
    private Long createTestTask(String title, Long userId) throws Exception {

        String requestBody = createTaskRequest(
                title,
                "Integration test task",
                "PENDING",
                "HIGH",
                LocalDate.now().plusDays(5),
                userId
        );

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        return taskRepository.findAll()
                .stream()
                .filter(task -> task.getTitle().equals(title))
                .findFirst()
                .orElseThrow()
                .getId();
    }


    // TEST 1: Create task successfully
    @Test
    void createTaskTest() throws Exception {

        Long userId = createTestUser("taskcreate@example.com");

        String requestBody = createTaskRequest(
                "Create Task Test",
                "Test task creation",
                "PENDING",
                "HIGH",
                LocalDate.now().plusDays(5),
                userId
        );

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Create Task Test"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }


    // TEST 2: Create task with blank title
    @Test
    void createTaskWithBlankTitleTest() throws Exception {

        Long userId = createTestUser("blanktitle@example.com");

        String requestBody = createTaskRequest(
                "",
                "Test task",
                "PENDING",
                "HIGH",
                LocalDate.now().plusDays(5),
                userId
        );

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }


    // TEST 3: Get all tasks
    @Test
    void getAllTasksTest() throws Exception {

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk());
    }


    // TEST 4: Get task by ID
    @Test
    void getTaskByIdTest() throws Exception {

        Long userId = createTestUser("gettask@example.com");

        Long taskId = createTestTask("Get Task Test", userId);

        mockMvc.perform(get("/api/tasks/" + taskId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Get Task Test"));
    }


    // TEST 5: Get task by non-existent ID
    @Test
    void getTaskByIdNotFoundTest() throws Exception {

        mockMvc.perform(get("/api/tasks/99999"))
                .andExpect(status().isNotFound());
    }


    // TEST 6: Update task successfully
    @Test
    void updateTaskTest() throws Exception {

        Long userId = createTestUser("updatetask@example.com");

        Long taskId = createTestTask("Original Task", userId);

        String requestBody = createTaskRequest(
                "Updated Task",
                "Updated description",
                "IN_PROGRESS",
                "MEDIUM",
                LocalDate.now().plusDays(10),
                userId
        );

        mockMvc.perform(put("/api/tasks/" + taskId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated Task"))
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
    }


    // TEST 7: Delete task successfully
    @Test
    void deleteTaskTest() throws Exception {

        Long userId = createTestUser("deletetask@example.com");

        Long taskId = createTestTask("Delete Task Test", userId);

        mockMvc.perform(delete("/api/tasks/" + taskId))
                .andExpect(status().isNoContent());

        assertTrue(taskRepository.findById(taskId).isEmpty());
    }


    // TEST 8: Delete task with non-existent ID
    @Test
    void deleteTaskNotFoundTest() throws Exception {

        mockMvc.perform(delete("/api/tasks/99999"))
                .andExpect(status().isNotFound());
    }


    // TEST 9: Search tasks by status
    @Test
    void getTasksByStatusTest() throws Exception {

        Long userId = createTestUser("statussearch@example.com");

        createTestTask("Status Search Task", userId);

        mockMvc.perform(get("/api/tasks/status/PENDING"))
                .andExpect(status().isOk());
    }


    // TEST 10: Search tasks by priority
    @Test
    void getTasksByPriorityTest() throws Exception {

        Long userId = createTestUser("prioritysearch@example.com");

        createTestTask("Priority Search Task", userId);

        mockMvc.perform(get("/api/tasks/priority/HIGH"))
                .andExpect(status().isOk());
    }


    // TEST 11: Search tasks by user ID
    @Test
    void getTasksByUserTest() throws Exception {

        Long userId = createTestUser("usersearch@example.com");

        createTestTask("User Search Task", userId);

        mockMvc.perform(get("/api/tasks/user/" + userId))
                .andExpect(status().isOk());
    }

}
