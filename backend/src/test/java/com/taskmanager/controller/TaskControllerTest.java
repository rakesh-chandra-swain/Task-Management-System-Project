package com.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.dto.TaskDTO;
import com.taskmanager.entity.Task;
import com.taskmanager.security.JwtAuthFilter;
import com.taskmanager.security.JwtUtil;
import com.taskmanager.service.TaskService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = TaskController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class))
class TaskControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private TaskService taskService;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private UserDetailsService userDetailsService;

    private final TaskDTO taskDTO = TaskDTO.builder()
            .id(100L).title("Fix bug").status(Task.Status.TODO)
            .projectId(10L).projectName("Alpha").build();

    @Test
    @DisplayName("POST /api/tasks - ADMIN creates task")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void createTask_admin() throws Exception {
        TaskDTO req = TaskDTO.builder().title("Fix bug").projectId(10L).build();
        when(taskService.createTask(any(TaskDTO.class), eq("admin@test.com"))).thenReturn(taskDTO);

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(100))
                .andExpect(jsonPath("$.title").value("Fix bug"));
    }

    @Test
    @DisplayName("POST /api/tasks - MEMBER gets 403")
    @WithMockUser(roles = "MEMBER")
    void createTask_memberForbidden() throws Exception {
        TaskDTO req = TaskDTO.builder().title("Task").projectId(10L).build();

        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/tasks/{id} - returns task")
    @WithMockUser(roles = "MEMBER")
    void getTask_success() throws Exception {
        when(taskService.getTaskById(100L)).thenReturn(taskDTO);

        mockMvc.perform(get("/api/tasks/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Fix bug"));
    }

    @Test
    @DisplayName("GET /api/tasks/project/{id} - returns tasks for project")
    @WithMockUser(roles = "MEMBER")
    void getTasksByProject_success() throws Exception {
        when(taskService.getTasksByProject(10L)).thenReturn(List.of(taskDTO));

        mockMvc.perform(get("/api/tasks/project/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].projectId").value(10));
    }

    @Test
    @DisplayName("GET /api/tasks/my - returns current user tasks")
    @WithMockUser(username = "member@test.com", roles = "MEMBER")
    void getMyTasks_success() throws Exception {
        when(taskService.getTasksByUser("member@test.com")).thenReturn(List.of(taskDTO));

        mockMvc.perform(get("/api/tasks/my"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(100));
    }

    @Test
    @DisplayName("PUT /api/tasks/{id} - ADMIN updates task")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void updateTask_admin() throws Exception {
        TaskDTO req = TaskDTO.builder().title("Updated").status(Task.Status.IN_PROGRESS).build();
        when(taskService.updateTask(eq(100L), any(TaskDTO.class), eq("admin@test.com")))
                .thenReturn(taskDTO);

        mockMvc.perform(put("/api/tasks/100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("PATCH /api/tasks/{id}/status - MEMBER updates status")
    @WithMockUser(username = "member@test.com", roles = "MEMBER")
    void updateStatus_member() throws Exception {
        TaskDTO updated = TaskDTO.builder().id(100L).status(Task.Status.DONE).build();
        when(taskService.updateTaskStatus(100L, Task.Status.DONE, "member@test.com")).thenReturn(updated);

        mockMvc.perform(patch("/api/tasks/100/status")
                        .param("status", "DONE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    @DisplayName("DELETE /api/tasks/{id} - ADMIN deletes task")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void deleteTask_admin() throws Exception {
        doNothing().when(taskService).deleteTask(100L, "admin@test.com");

        mockMvc.perform(delete("/api/tasks/100"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/tasks/{id} - MEMBER gets 403")
    @WithMockUser(roles = "MEMBER")
    void deleteTask_memberForbidden() throws Exception {
        mockMvc.perform(delete("/api/tasks/100"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/tasks/dashboard - returns stats map")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void getDashboard_success() throws Exception {
        Map<String, Long> stats = Map.of("total", 5L, "completed", 2L, "overdue", 1L);
        when(taskService.getDashboardStats("admin@test.com")).thenReturn(stats);

        mockMvc.perform(get("/api/tasks/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(5))
                .andExpect(jsonPath("$.completed").value(2));
    }
}
