package com.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.dto.ProjectDTO;
import com.taskmanager.dto.UserDTO;
import com.taskmanager.entity.User;
import com.taskmanager.security.JwtAuthFilter;
import com.taskmanager.security.JwtUtil;
import com.taskmanager.service.ProjectService;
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

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ProjectController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class))
class ProjectControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private ProjectService projectService;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private UserDetailsService userDetailsService;

    private final UserDTO adminDTO = UserDTO.builder().id(1L).name("Admin")
            .email("admin@test.com").role(User.Role.ADMIN).build();

    private final ProjectDTO projectDTO = ProjectDTO.builder()
            .id(10L).name("Alpha").description("Desc").createdBy(adminDTO)
            .members(List.of()).taskCount(0).build();

    @Test
    @DisplayName("POST /api/projects - ADMIN creates project")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void createProject_admin() throws Exception {
        ProjectDTO req = ProjectDTO.builder().name("Alpha").description("Desc").build();
        when(projectService.createProject(any(ProjectDTO.class), eq("admin@test.com")))
                .thenReturn(projectDTO);

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("Alpha"));
    }

    @Test
    @DisplayName("POST /api/projects - MEMBER gets 403")
    @WithMockUser(username = "member@test.com", roles = "MEMBER")
    void createProject_memberForbidden() throws Exception {
        ProjectDTO req = ProjectDTO.builder().name("Alpha").build();

        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("GET /api/projects - returns list")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void getAllProjects_success() throws Exception {
        when(projectService.getAllProjects("admin@test.com")).thenReturn(List.of(projectDTO));

        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Alpha"));
    }

    @Test
    @DisplayName("GET /api/projects/{id} - returns project")
    @WithMockUser(roles = "MEMBER")
    void getProject_success() throws Exception {
        when(projectService.getProjectById(10L)).thenReturn(projectDTO);

        mockMvc.perform(get("/api/projects/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    @DisplayName("PUT /api/projects/{id} - ADMIN updates project")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void updateProject_admin() throws Exception {
        ProjectDTO req = ProjectDTO.builder().name("Beta").description("New").build();
        when(projectService.updateProject(eq(10L), any(ProjectDTO.class), eq("admin@test.com")))
                .thenReturn(projectDTO);

        mockMvc.perform(put("/api/projects/10")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("DELETE /api/projects/{id} - ADMIN deletes project")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void deleteProject_admin() throws Exception {
        doNothing().when(projectService).deleteProject(10L, "admin@test.com");

        mockMvc.perform(delete("/api/projects/10"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("POST /api/projects/{id}/members/{uid} - ADMIN adds member")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void addMember_admin() throws Exception {
        doNothing().when(projectService).addMember(10L, 2L, "admin@test.com");

        mockMvc.perform(post("/api/projects/10/members/2"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("DELETE /api/projects/{id}/members/{uid} - ADMIN removes member")
    @WithMockUser(username = "admin@test.com", roles = "ADMIN")
    void removeMember_admin() throws Exception {
        doNothing().when(projectService).removeMember(10L, 2L, "admin@test.com");

        mockMvc.perform(delete("/api/projects/10/members/2"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("DELETE /api/projects/{id}/members/{uid} - MEMBER gets 403")
    @WithMockUser(roles = "MEMBER")
    void removeMember_memberForbidden() throws Exception {
        mockMvc.perform(delete("/api/projects/10/members/2"))
                .andExpect(status().isForbidden());
    }
}
