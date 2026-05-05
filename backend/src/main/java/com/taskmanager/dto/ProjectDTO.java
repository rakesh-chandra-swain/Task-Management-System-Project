package com.taskmanager.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ProjectDTO {
    private Long id;

    @NotNull
    private String name;

    private String description;
    private UserDTO createdBy;
    private List<UserDTO> members;
    private int taskCount;
}
