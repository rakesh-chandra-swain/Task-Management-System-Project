package com.taskmanager.service;

import com.taskmanager.dto.ProjectDTO;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.ProjectMember;
import com.taskmanager.entity.User;
import com.taskmanager.exception.CustomException;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.ProjectMemberRepository;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.impl.ProjectServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjectServiceImplTest {

    @Mock private ProjectRepository projectRepository;
    @Mock private UserRepository userRepository;
    @Mock private ProjectMemberRepository projectMemberRepository;
    @Mock private UserServiceImpl userService;

    @InjectMocks private ProjectServiceImpl projectService;

    private User admin;
    private User member;
    private Project project;

    @BeforeEach
    void setUp() {
        admin = User.builder().id(1L).name("Admin").email("admin@test.com")
                .role(User.Role.ADMIN).build();
        member = User.builder().id(2L).name("Member").email("member@test.com")
                .role(User.Role.MEMBER).build();
        project = Project.builder().id(10L).name("Alpha").description("Desc")
                .createdBy(admin).tasks(new ArrayList<>()).build();
    }

    @Test
    @DisplayName("createProject - saves and returns DTO")
    void createProject_success() {
        ProjectDTO dto = ProjectDTO.builder().name("Alpha").description("Desc").build();

        when(userService.findByEmail("admin@test.com")).thenReturn(admin);
        when(projectRepository.save(any(Project.class))).thenReturn(project);
        when(projectMemberRepository.findByProjectId(10L)).thenReturn(List.of());
        when(userService.toDTO(admin)).thenReturn(
                com.taskmanager.dto.UserDTO.builder().id(1L).name("Admin")
                        .email("admin@test.com").role(User.Role.ADMIN).build());

        ProjectDTO result = projectService.createProject(dto, "admin@test.com");

        assertThat(result.getName()).isEqualTo("Alpha");
        verify(projectRepository).save(any(Project.class));
    }

    @Test
    @DisplayName("getProjectById - found returns DTO")
    void getProjectById_found() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(projectMemberRepository.findByProjectId(10L)).thenReturn(List.of());
        when(userService.toDTO(admin)).thenReturn(
                com.taskmanager.dto.UserDTO.builder().id(1L).name("Admin")
                        .email("admin@test.com").role(User.Role.ADMIN).build());

        ProjectDTO result = projectService.getProjectById(10L);

        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.getName()).isEqualTo("Alpha");
    }

    @Test
    @DisplayName("getProjectById - not found throws ResourceNotFoundException")
    void getProjectById_notFound_throws() {
        when(projectRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projectService.getProjectById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("getAllProjects - ADMIN gets all projects")
    void getAllProjects_adminGetsAll() {
        when(userService.findByEmail("admin@test.com")).thenReturn(admin);
        when(projectRepository.findAll()).thenReturn(List.of(project));
        when(projectMemberRepository.findByProjectId(10L)).thenReturn(List.of());
        when(userService.toDTO(admin)).thenReturn(
                com.taskmanager.dto.UserDTO.builder().id(1L).name("Admin")
                        .email("admin@test.com").role(User.Role.ADMIN).build());

        List<ProjectDTO> result = projectService.getAllProjects("admin@test.com");

        assertThat(result).hasSize(1);
        verify(projectRepository).findAll();
    }

    @Test
    @DisplayName("getAllProjects - MEMBER gets accessible projects only")
    void getAllProjects_memberGetsAccessible() {
        when(userService.findByEmail("member@test.com")).thenReturn(member);
        when(projectRepository.findAllAccessibleByUser(member)).thenReturn(List.of(project));
        when(projectMemberRepository.findByProjectId(10L)).thenReturn(List.of());
        when(userService.toDTO(admin)).thenReturn(
                com.taskmanager.dto.UserDTO.builder().id(1L).name("Admin")
                        .email("admin@test.com").role(User.Role.ADMIN).build());

        List<ProjectDTO> result = projectService.getAllProjects("member@test.com");

        assertThat(result).hasSize(1);
        verify(projectRepository).findAllAccessibleByUser(member);
        verify(projectRepository, never()).findAll();
    }

    @Test
    @DisplayName("updateProject - updates name and description")
    void updateProject_success() {
        ProjectDTO dto = ProjectDTO.builder().name("Beta").description("New Desc").build();

        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(projectRepository.save(project)).thenReturn(project);
        when(projectMemberRepository.findByProjectId(10L)).thenReturn(List.of());
        when(userService.toDTO(admin)).thenReturn(
                com.taskmanager.dto.UserDTO.builder().id(1L).name("Admin")
                        .email("admin@test.com").role(User.Role.ADMIN).build());

        ProjectDTO result = projectService.updateProject(10L, dto, "admin@test.com");

        assertThat(result.getName()).isEqualTo("Beta");
    }

    @Test
    @DisplayName("deleteProject - calls deleteById")
    void deleteProject_success() {
        when(projectRepository.existsById(10L)).thenReturn(true);

        projectService.deleteProject(10L, "admin@test.com");

        verify(projectRepository).deleteById(10L);
    }

    @Test
    @DisplayName("deleteProject - not found throws ResourceNotFoundException")
    void deleteProject_notFound_throws() {
        when(projectRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> projectService.deleteProject(99L, "admin@test.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("addMember - saves new ProjectMember")
    void addMember_success() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(userRepository.findById(2L)).thenReturn(Optional.of(member));
        when(projectMemberRepository.existsByUserAndProject(member, project)).thenReturn(false);

        projectService.addMember(10L, 2L, "admin@test.com");

        verify(projectMemberRepository).save(any(ProjectMember.class));
    }

    @Test
    @DisplayName("addMember - already member throws CustomException")
    void addMember_alreadyMember_throws() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(userRepository.findById(2L)).thenReturn(Optional.of(member));
        when(projectMemberRepository.existsByUserAndProject(member, project)).thenReturn(true);

        assertThatThrownBy(() -> projectService.addMember(10L, 2L, "admin@test.com"))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("already a member");
    }

    @Test
    @DisplayName("removeMember - calls deleteByUserAndProject")
    void removeMember_success() {
        when(projectRepository.findById(10L)).thenReturn(Optional.of(project));
        when(userRepository.findById(2L)).thenReturn(Optional.of(member));

        projectService.removeMember(10L, 2L, "admin@test.com");

        verify(projectMemberRepository).deleteByUserAndProject(member, project);
    }
}
