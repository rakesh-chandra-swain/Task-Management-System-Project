package com.taskmanager.exception;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskmanager.controller.AuthController;
import com.taskmanager.dto.RegisterRequest;
import com.taskmanager.entity.User;
import com.taskmanager.security.JwtAuthFilter;
import com.taskmanager.security.JwtUtil;
import com.taskmanager.service.AuthService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = AuthController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtAuthFilter.class))
class GlobalExceptionHandlerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private AuthService authService;
    @MockBean private JwtUtil jwtUtil;
    @MockBean private UserDetailsService userDetailsService;

    @Test
    @DisplayName("CustomException - returns correct status and message")
    void customException_returnsCorrectResponse() throws Exception {
        when(authService.register(any())).thenThrow(
                new CustomException("Email already in use", HttpStatus.CONFLICT));

        RegisterRequest req = new RegisterRequest("A", "a@b.com", "pass", User.Role.MEMBER);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already in use"))
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("ResourceNotFoundException - returns 404")
    void resourceNotFoundException_returns404() throws Exception {
        when(authService.register(any())).thenThrow(
                new ResourceNotFoundException("User not found"));

        RegisterRequest req = new RegisterRequest("A", "a@b.com", "pass", User.Role.MEMBER);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    @DisplayName("MethodArgumentNotValidException - returns 400 with field errors")
    void validationException_returns400WithFieldErrors() throws Exception {
        // Send invalid email to trigger @Email validation
        RegisterRequest req = new RegisterRequest("A", "not-an-email", "pass", User.Role.MEMBER);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.email").exists());
    }

    @Test
    @DisplayName("Generic Exception - returns 500")
    void genericException_returns500() throws Exception {
        when(authService.register(any())).thenThrow(new RuntimeException("Unexpected error"));

        RegisterRequest req = new RegisterRequest("A", "a@b.com", "pass", User.Role.MEMBER);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Unexpected error")));
    }
}
