package com.taskmanager.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class ResetPasswordRequest {

    @NotNull
    private String token;

    @NotNull
    @Size(min = 6, message = "Password must be at least 6 characters")
    private String newPassword;
}
