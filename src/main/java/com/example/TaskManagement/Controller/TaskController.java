
package com.example.TaskManagement.Controller;

import com.example.TaskManagement.dto.TaskSearchResponseDTO;
import com.example.TaskManagement.dto.TaskRequestDTO;
import com.example.TaskManagement.dto.TaskResponseDTO;
import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.TaskPriority;
import com.example.TaskManagement.Service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
// Testing automatic Jenkins CI trigger
// Jenkins CI/CD webhook testing
@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // CREATE TASK
    @PostMapping
    public ResponseEntity<TaskResponseDTO> createTask(
            @Valid @RequestBody TaskRequestDTO dto) {

        TaskResponseDTO response = taskService.createTask(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL TASKS
    @GetMapping
    public ResponseEntity<List<TaskResponseDTO>> getAllTasks() {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(taskService.getAllTasks());
    }

    // GET TASK BY ID
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> getTaskById(
            @PathVariable Long id) {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(taskService.getTaskById(id));
    }

    // UPDATE TASK
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequestDTO dto) {

        TaskResponseDTO response =
                taskService.updateTask(id, dto);

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    // DELETE TASK
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long id) {

        taskService.deleteTask(id);

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    // SEARCH TASK BY STATUS
    @GetMapping("/status/{status}")
    public ResponseEntity<TaskSearchResponseDTO> getTasksByStatus(
            @PathVariable TaskStatus status) {

        List<TaskResponseDTO> tasks =
                taskService.getTasksByStatus(status);

        TaskSearchResponseDTO response;

        if (tasks.isEmpty()) {

            response = new TaskSearchResponseDTO(
                    "No tasks found with status " + status,
                    HttpStatus.OK.value(),
                    tasks
            );

        } else {

            response = new TaskSearchResponseDTO(
                    "Tasks retrieved successfully",
                    HttpStatus.OK.value(),
                    tasks
            );
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    // SEARCH TASK BY PRIORITY
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByPriority(
            @PathVariable TaskPriority priority) {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(taskService.getTasksByPriority(priority));
    }

    // SEARCH TASK BY USER
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskResponseDTO>> getTasksByUser(
            @PathVariable Long userId) {

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(taskService.getTasksByUser(userId));
    }
}
