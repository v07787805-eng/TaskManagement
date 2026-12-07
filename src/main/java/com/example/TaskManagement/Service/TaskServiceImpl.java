package com.example.TaskManagement.Service;
import com.example.TaskManagement.Exception.DuplicateResourceException;
import com.example.TaskManagement.dto.TaskRequestDTO;
import com.example.TaskManagement.dto.TaskResponseDTO;
import com.example.TaskManagement.dto.UserDTO;

import com.example.TaskManagement.Exception.ResourceNotFoundException;

import com.example.TaskManagement.model.Task;
import com.example.TaskManagement.model.User;
import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.TaskPriority;

import com.example.TaskManagement.Repository.TaskRepository;
import com.example.TaskManagement.Repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskServiceImpl(
            TaskRepository taskRepository,
            UserRepository userRepository) {

        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    @Override
    public TaskResponseDTO createTask(TaskRequestDTO dto) {
        if (taskRepository.existsByTitleAndAssignedUser_Id(
                dto.getTitle(),
                dto.getUserId())) {

            throw new DuplicateResourceException(
                    "Task already exists for this user"
            );
        }
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: "
                                        + dto.getUserId()
                        )
                );

        Task task = convertToEntity(dto);
        task.setAssignedUser(user);

        Task savedTask = taskRepository.save(task);

        return convertToDTO(savedTask);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getAllTasks() {

        return taskRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
//        .map(task -> convertToDTO(task))
    }

    @Override
    @Transactional(readOnly = true)
    public TaskResponseDTO getTaskById(Long id) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id
                        )
                );

        return convertToDTO(task);
    }


    @Override
    public TaskResponseDTO updateTask(
            Long id,
            TaskRequestDTO dto) {

        // 1. Find existing task
        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id
                        )
                );

        // 2. Find assigned user
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with ID: "
                                        + dto.getUserId()
                        )
                );

        // 3. Check duplicate task title for the same user
        if (taskRepository.existsByTitleAndAssignedUser_IdAndIdNot(
                dto.getTitle(),
                dto.getUserId(),
                id)) {

            throw new DuplicateResourceException(
                    "Task already exists for this user"
            );
        }

        // 4. Update task fields
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setPriority(dto.getPriority());
        task.setDueDate(dto.getDueDate());
        task.setAssignedUser(user);

        // 5. Save updated task
        Task updatedTask = taskRepository.save(task);

        // 6. Convert entity to DTO
        return convertToDTO(updatedTask);
    }


    @Override
    public void deleteTask(Long id) {

        Task task = taskRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Task not found with ID: " + id
                        )
                );

        taskRepository.delete(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByStatus(
            TaskStatus status) {

        return taskRepository.findByStatus(status)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByPriority(
            TaskPriority priority) {

        return taskRepository.findByPriority(priority)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponseDTO> getTasksByUser(
            Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + userId
            );
        }

        return taskRepository.findByAssignedUser_Id(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    private Task convertToEntity(TaskRequestDTO dto) {

        Task task = new Task();

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setPriority(dto.getPriority());
        task.setDueDate(dto.getDueDate());

        return task;
    }

    private TaskResponseDTO convertToDTO(Task task) {

        TaskResponseDTO dto = new TaskResponseDTO();

        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDueDate(task.getDueDate());

        User user = task.getAssignedUser();

        if (user != null) {

            UserDTO userDTO = new UserDTO(
                    user.getId(),
                    user.getName(),
                    user.getEmail()
            );

            dto.setAssignedUser(userDTO);
        }

        return dto;
    }
}
