    package com.example.TaskManagement.Service;


    import com.example.TaskManagement.dto.TaskRequestDTO;
    import com.example.TaskManagement.dto.TaskResponseDTO;
    import com.example.TaskManagement.model.TaskStatus;
    import com.example.TaskManagement.model.TaskPriority;

    import java.util.List;

    public interface TaskService {

        TaskResponseDTO createTask(TaskRequestDTO dto);

        List<TaskResponseDTO> getAllTasks();

        TaskResponseDTO getTaskById(Long id);

        TaskResponseDTO updateTask(Long id, TaskRequestDTO dto);

        void deleteTask(Long id);

        List<TaskResponseDTO> getTasksByStatus(TaskStatus status);

        List<TaskResponseDTO> getTasksByPriority(TaskPriority priority);

        List<TaskResponseDTO> getTasksByUser(Long userId);
    }
