package com.taskmanager.service;

import com.taskmanager.dto.ProjectDTO;

import java.util.List;

public interface ProjectService {
    ProjectDTO createProject(ProjectDTO dto, String creatorEmail);
    ProjectDTO getProjectById(Long id);
    List<ProjectDTO> getAllProjects(String userEmail);
    ProjectDTO updateProject(Long id, ProjectDTO dto, String userEmail);
    void deleteProject(Long id, String userEmail);
    void addMember(Long projectId, Long userId, String adminEmail);
    void removeMember(Long projectId, Long userId, String adminEmail);
}
