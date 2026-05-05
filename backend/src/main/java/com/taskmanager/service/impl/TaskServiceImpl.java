package com.taskmanager.service.impl;

import com.taskmanager.dto.TaskDTO;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.service.TaskService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final UserServiceImpl userService;

    @Override
    public TaskDTO createTask(TaskDTO dto, String creatorEmail) {
        Project project = projectRepository.findById(dto.getProjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Project", dto.getProjectId()));

        Task task = Task.builder()
                .title(dto.getTitle())
                .description(dto.getDescription())
                .status(dto.getStatus() != null ? dto.getStatus() : Task.Status.TODO)
                .dueDate(dto.getDueDate())
                .project(project)
                .build();

        if (dto.getAssignedToId() != null) {
            User assignee = userService.findByEmail(
                    userService.getUserById(dto.getAssignedToId()).getEmail()
            );
            task.setAssignedTo(assignee);
        }

        return toDTO(taskRepository.save(task));
    }

    @Override
    public TaskDTO getTaskById(Long id) {
        return toDTO(taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id)));
    }

    @Override
    public List<TaskDTO> getTasksByProject(Long projectId) {
        return taskRepository.findByProjectId(projectId).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public List<TaskDTO> getTasksByUser(String userEmail) {
        User user = userService.findByEmail(userEmail);
        return taskRepository.findByAssignedTo(user).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public TaskDTO updateTask(Long id, TaskDTO dto, String userEmail) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));

        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setStatus(dto.getStatus());
        task.setDueDate(dto.getDueDate());

        if (dto.getAssignedToId() != null) {
            User assignee = userService.findByEmail(
                    userService.getUserById(dto.getAssignedToId()).getEmail()
            );
            task.setAssignedTo(assignee);
        }

        return toDTO(taskRepository.save(task));
    }

    @Override
    public TaskDTO updateTaskStatus(Long id, Task.Status status, String userEmail) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task", id));
        task.setStatus(status);
        return toDTO(taskRepository.save(task));
    }

    @Override
    public void deleteTask(Long id, String userEmail) {
        if (!taskRepository.existsById(id)) {
            throw new ResourceNotFoundException("Task", id);
        }
        taskRepository.deleteById(id);
    }

    @Override
    public Map<String, Long> getDashboardStats(String userEmail) {
        User user = userService.findByEmail(userEmail);
        Map<String, Long> stats = new HashMap<>();

        List<Task> allTasks = user.getRole() == User.Role.ADMIN
                ? taskRepository.findAll()
                : taskRepository.findByAssignedTo(user);

        stats.put("total", (long) allTasks.size());
        stats.put("completed", allTasks.stream().filter(t -> t.getStatus() == Task.Status.DONE).count());
        stats.put("inProgress", allTasks.stream().filter(t -> t.getStatus() == Task.Status.IN_PROGRESS).count());
        stats.put("todo", allTasks.stream().filter(t -> t.getStatus() == Task.Status.TODO).count());
        stats.put("overdue", allTasks.stream()
                .filter(t -> t.getDueDate() != null
                        && t.getDueDate().isBefore(LocalDate.now())
                        && t.getStatus() != Task.Status.DONE)
                .count());

        return stats;
    }

    private TaskDTO toDTO(Task task) {
        return TaskDTO.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .dueDate(task.getDueDate())
                .assignedTo(task.getAssignedTo() != null ? userService.toDTO(task.getAssignedTo()) : null)
                .assignedToId(task.getAssignedTo() != null ? task.getAssignedTo().getId() : null)
                .projectId(task.getProject().getId())
                .projectName(task.getProject().getName())
                .build();
    }
}
