package com.example.TaskManagement.Repository;


import com.example.TaskManagement.model.Task;
import com.example.TaskManagement.model.TaskStatus;
import com.example.TaskManagement.model.TaskPriority;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository
        extends JpaRepository<Task, Long> {

    List<Task> findByStatus(TaskStatus status);

    List<Task> findByPriority(TaskPriority priority);

    List<Task> findByAssignedUser_Id(Long userId);

    boolean existsByTitleAndAssignedUser_Id(
            String title,
            Long userId
    );
    boolean existsByTitleAndAssignedUser_IdAndIdNot(
            String title,
            Long userId,
            Long taskId
    );
}

