package com.taskmanager.service;

import com.taskmanager.dto.TaskDTO;
import com.taskmanager.entity.Task;

import java.util.List;
import java.util.Map;

public interface TaskService {
    TaskDTO createTask(TaskDTO dto, String creatorEmail);
    TaskDTO getTaskById(Long id);
    List<TaskDTO> getTasksByProject(Long projectId);
    List<TaskDTO> getTasksByUser(String userEmail);
    TaskDTO updateTask(Long id, TaskDTO dto, String userEmail);
    TaskDTO updateTaskStatus(Long id, Task.Status status, String userEmail);
    void deleteTask(Long id, String userEmail);
    Map<String, Long> getDashboardStats(String userEmail);
}
