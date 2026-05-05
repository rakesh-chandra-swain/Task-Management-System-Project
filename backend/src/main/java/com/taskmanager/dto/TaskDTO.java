package com.taskmanager.dto;

import com.taskmanager.entity.Task;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TaskDTO {
    private Long id;

    @NotNull
    private String title;

    private String description;
    private Task.Status status;
    private LocalDate dueDate;
    private UserDTO assignedTo;
    private Long assignedToId;
    private Long projectId;
    private String projectName;
}
