package com.taskmanager.service.impl;

import com.taskmanager.dto.ProjectDTO;
import com.taskmanager.dto.UserDTO;
import com.taskmanager.entity.Project;
import com.taskmanager.entity.ProjectMember;
import com.taskmanager.entity.User;
import com.taskmanager.exception.CustomException;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.ProjectMemberRepository;
import com.taskmanager.repository.ProjectRepository;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserServiceImpl userService;

    @Override
    public ProjectDTO createProject(ProjectDTO dto, String creatorEmail) {
        User creator = userService.findByEmail(creatorEmail);
        Project project = Project.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .createdBy(creator)
                .build();
        return toDTO(projectRepository.save(project));
    }

    @Override
    public ProjectDTO getProjectById(Long id) {
        return toDTO(projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id)));
    }

    @Override
    public List<ProjectDTO> getAllProjects(String userEmail) {
        User user = userService.findByEmail(userEmail);
        if (user.getRole() == User.Role.ADMIN) {
            return projectRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
        }
        return projectRepository.findAllAccessibleByUser(user).stream()
                .map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    public ProjectDTO updateProject(Long id, ProjectDTO dto, String userEmail) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));
        project.setName(dto.getName());
        project.setDescription(dto.getDescription());
        return toDTO(projectRepository.save(project));
    }

    @Override
    @Transactional
    public void deleteProject(Long id, String userEmail) {
        if (!projectRepository.existsById(id)) {
            throw new ResourceNotFoundException("Project", id);
        }
        projectRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void addMember(Long projectId, Long userId, String adminEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        if (projectMemberRepository.existsByUserAndProject(user, project)) {
            throw new CustomException("User is already a member", HttpStatus.CONFLICT);
        }

        projectMemberRepository.save(ProjectMember.builder().user(user).project(project).build());
    }

    @Override
    @Transactional
    public void removeMember(Long projectId, Long userId, String adminEmail) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        projectMemberRepository.deleteByUserAndProject(user, project);
    }

    private ProjectDTO toDTO(Project project) {
        List<UserDTO> members = projectMemberRepository.findByProjectId(project.getId())
                .stream()
                .map(pm -> userService.toDTO(pm.getUser()))
                .collect(Collectors.toList());

        return ProjectDTO.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .createdBy(userService.toDTO(project.getCreatedBy()))
                .members(members)
                .taskCount(project.getTasks() != null ? project.getTasks().size() : 0)
                .build();
    }
}
