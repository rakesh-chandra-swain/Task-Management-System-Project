package com.taskmanager.service;

import com.taskmanager.dto.UserDTO;
import com.taskmanager.entity.User;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock private UserRepository userRepository;
    @InjectMocks private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L).name("Bob").email("bob@test.com")
                .password("encoded").role(User.Role.ADMIN)
                .build();
    }

    @Test
    @DisplayName("getAllUsers - returns mapped DTOs")
    void getAllUsers_returnsList() {
        when(userRepository.findAll()).thenReturn(List.of(user));

        List<UserDTO> result = userService.getAllUsers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getEmail()).isEqualTo("bob@test.com");
        assertThat(result.get(0).getRole()).isEqualTo(User.Role.ADMIN);
    }

    @Test
    @DisplayName("getAllUsers - empty list returns empty")
    void getAllUsers_empty() {
        when(userRepository.findAll()).thenReturn(List.of());
        assertThat(userService.getAllUsers()).isEmpty();
    }

    @Test
    @DisplayName("getUserById - found returns DTO")
    void getUserById_found() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserDTO dto = userService.getUserById(1L);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Bob");
    }

    @Test
    @DisplayName("getUserById - not found throws ResourceNotFoundException")
    void getUserById_notFound_throws() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("User");
    }

    @Test
    @DisplayName("getCurrentUser - returns DTO for email")
    void getCurrentUser_success() {
        when(userRepository.findByEmail("bob@test.com")).thenReturn(Optional.of(user));

        UserDTO dto = userService.getCurrentUser("bob@test.com");

        assertThat(dto.getEmail()).isEqualTo("bob@test.com");
    }

    @Test
    @DisplayName("findByEmail - not found throws ResourceNotFoundException")
    void findByEmail_notFound_throws() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findByEmail("nobody@test.com"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("toDTO - maps all fields correctly")
    void toDTO_mapsCorrectly() {
        UserDTO dto = userService.toDTO(user);

        assertThat(dto.getId()).isEqualTo(1L);
        assertThat(dto.getName()).isEqualTo("Bob");
        assertThat(dto.getEmail()).isEqualTo("bob@test.com");
        assertThat(dto.getRole()).isEqualTo(User.Role.ADMIN);
    }
}
