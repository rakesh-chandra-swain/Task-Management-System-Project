package com.taskmanager.service;

import com.taskmanager.dto.TaskDTO;
import com.taskmanager.dto.UserDTO;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.TaskRepository;
import com.taskmanager.service.impl.TaskServiceImpl;
import com.taskmanager.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock private TaskRepository taskRepository;
    @Mock private ProjectRepository projectRepository;
    @Mock private UserServiceImpl userService;

    @InjectMocks private TaskServiceImpl taskService;

    private User admin;
    private User member;
    private Project project;
    private Task task;

    @BeforeEach
    void setUp() {
        admin = User.builder().id(1L).name("Admin").email("admin@test.com")
                .role(User.Role.ADMIN).build();
        member = User.builder().id(2L).name("Member").email("member@test.com")
                .role(User.Role.MEMBER).build();
        project = Project.builder().id(10L).name("Alpha").createdBy(admin).build();
        task = Task.builder().id(100L).title("Fix bug").description("Critical")
                .status(Task.Status.TODO).project(project).assignedTo(member).build();
    }

    @Test
    @DisplayName("createTask - creates task without assignee")
    void createTask_noAssignee() {
        TaskDTO dto = TaskDTO.builder().title("New Task").projectId(10L)
                .status(Task.Status.TODO).build();

        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(taskRepository.save(any(Task.class))).thenReturn(task);

        TaskDTO result = taskService.createTask(dto, "admin@test.com");

        assertThat(result.getTitle()).isEqualTo("Fix bug");
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("createTask - project not found throws ResourceNotFoundException")
    void createTask_projectNotFound_throws() {
        TaskDTO dto = TaskDTO.builder().title("Task").projectId(99L).build();
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(dto, "admin@test.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("createTask - defaults status to TODO when null")
    void createTask_nullStatus_defaultsTodo() {
        TaskDTO dto = TaskDTO.builder().title("Task").projectId(10L).status(null).build();

        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> {
            Task t = inv.getArgument(0);
            assertThat(t.getStatus()).isEqualTo(Task.Status.TODO);
            t.setId(1L);
            return t;
        });

        taskService.createTask(dto, "admin@test.com");
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    @DisplayName("getTaskById - found returns DTO")
    void getTaskById_found() {
        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));
        when(userService.toDTO(member)).thenReturn(
                UserDTO.builder().id(2L).name("Member").email("member@test.com").build());

        TaskDTO result = taskService.getTaskById(100L);

        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getTitle()).isEqualTo("Fix bug");
        assertThat(result.getProjectId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("getTaskById - not found throws ResourceNotFoundException")
    void getTaskById_notFound_throws() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getTasksByProject - returns list of DTOs")
    void getTasksByProject_returnsList() {
        when(taskRepository.findByProjectId(10L)).thenReturn(List.of(task));
        when(userService.toDTO(member)).thenReturn(
                UserDTO.builder().id(2L).name("Member").build());

        List<TaskDTO> result = taskService.getTasksByProject(10L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getProjectId()).isEqualTo(10L);
    }

    @Test
    @DisplayName("getTasksByUser - returns tasks assigned to user")
    void getTasksByUser_returnsList() {
        when(userService.findByEmail("member@test.com")).thenReturn(member);
        when(taskRepository.findByAssignedTo(member)).thenReturn(List.of(task));
        when(userService.toDTO(member)).thenReturn(
                UserDTO.builder().id(2L).name("Member").build());

        List<TaskDTO> result = taskService.getTasksByUser("member@test.com");

        assertThat(result).hasSize(1);
    }

    @Test
    @DisplayName("updateTask - updates fields and saves")
    void updateTask_success() {
        TaskDTO dto = TaskDTO.builder().title("Updated").description("New desc")
                .status(Task.Status.IN_PROGRESS).build();

        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);
        when(userService.toDTO(member)).thenReturn(
                UserDTO.builder().id(2L).name("Member").build());

        TaskDTO result = taskService.updateTask(100L, dto, "admin@test.com");

        assertThat(task.getTitle()).isEqualTo("Updated");
        assertThat(task.getStatus()).isEqualTo(Task.Status.IN_PROGRESS);
        verify(taskRepository).save(task);
    }

    @Test
    @DisplayName("updateTaskStatus - changes status only")
    void updateTaskStatus_success() {
        when(taskRepository.findById(100L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);
        when(userService.toDTO(member)).thenReturn(
                UserDTO.builder().id(2L).name("Member").build());

        TaskDTO result = taskService.updateTaskStatus(100L, Task.Status.DONE, "member@test.com");

        assertThat(task.getStatus()).isEqualTo(Task.Status.DONE);
    }

    @Test
    @DisplayName("updateTaskStatus - not found throws ResourceNotFoundException")
    void updateTaskStatus_notFound_throws() {
        when(taskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTaskStatus(999L, Task.Status.DONE, "user@test.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("deleteTask - calls deleteById")
    void deleteTask_success() {
        when(taskRepository.existsById(100L)).thenReturn(true);

        taskService.deleteTask(100L, "admin@test.com");

        verify(taskRepository).deleteById(100L);
    }

    @Test
    @DisplayName("deleteTask - not found throws ResourceNotFoundException")
    void deleteTask_notFound_throws() {
        when(taskRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> taskService.deleteTask(999L, "admin@test.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getDashboardStats - ADMIN gets all task stats")
    void getDashboardStats_admin() {
        Task done = Task.builder().status(Task.Status.DONE).project(project).build();
        Task inProgress = Task.builder().status(Task.Status.IN_PROGRESS).project(project).build();
        Task overdue = Task.builder().status(Task.Status.TODO)
                .dueDate(LocalDate.now().minusDays(1)).project(project).build();

        when(userService.findByEmail("admin@test.com")).thenReturn(admin);
        when(taskRepository.findAll()).thenReturn(List.of(task, done, inProgress, overdue));

        Map<String, Long> stats = taskService.getDashboardStats("admin@test.com");

        assertThat(stats.get("total")).isEqualTo(4L);
        assertThat(stats.get("completed")).isEqualTo(1L);
        assertThat(stats.get("inProgress")).isEqualTo(1L);
        assertThat(stats.get("todo")).isEqualTo(2L);
        assertThat(stats.get("overdue")).isEqualTo(1L);
    }

    @Test
    @DisplayName("getDashboardStats - MEMBER gets only assigned task stats")
    void getDashboardStats_member() {
        when(userService.findByEmail("member@test.com")).thenReturn(member);
        when(taskRepository.findByAssignedTo(member)).thenReturn(List.of(task));

        Map<String, Long> stats = taskService.getDashboardStats("member@test.com");

        assertThat(stats.get("total")).isEqualTo(1L);
        verify(taskRepository).findByAssignedTo(member);
        verify(taskRepository, never()).findAll();
    }

    @Test
    @DisplayName("getDashboardStats - overdue excludes DONE tasks")
    void getDashboardStats_overdueExcludesDone() {
        Task donePast = Task.builder().status(Task.Status.DONE)
                .dueDate(LocalDate.now().minusDays(5)).project(project).build();

        when(userService.findByEmail("admin@test.com")).thenReturn(admin);
        when(taskRepository.findAll()).thenReturn(List.of(donePast));

        Map<String, Long> stats = taskService.getDashboardStats("admin@test.com");

        assertThat(stats.get("overdue")).isEqualTo(0L);
    }
}
