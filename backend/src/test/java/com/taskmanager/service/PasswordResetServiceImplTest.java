package com.taskmanager.service;

import com.taskmanager.entity.PasswordResetToken;
import com.taskmanager.entity.User;
import com.taskmanager.exception.CustomException;
import com.taskmanager.exception.ResourceNotFoundException;
import com.taskmanager.repository.PasswordResetTokenRepository;
import com.taskmanager.repository.UserRepository;
import com.taskmanager.service.impl.PasswordResetServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordResetTokenRepository tokenRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private PasswordResetServiceImpl passwordResetService;

    private User user;

    @BeforeEach
    void setUp() {
        user = User.builder().id(1L).name("Alice").email("alice@test.com")
                .password("encoded").role(User.Role.MEMBER).build();
    }

    @Test
    @DisplayName("forgotPassword - generates and returns token")
    void forgotPassword_success() {
        when(userRepository.findByEmail("alice@test.com")).thenReturn(Optional.of(user));
        doNothing().when(tokenRepository).deleteAllByUser(user);
        when(tokenRepository.save(any(PasswordResetToken.class))).thenAnswer(inv -> inv.getArgument(0));

        String token = passwordResetService.forgotPassword("alice@test.com");

        assertThat(token).isNotNull().isNotBlank();
        verify(tokenRepository).deleteAllByUser(user);
        verify(tokenRepository).save(any(PasswordResetToken.class));
    }

    @Test
    @DisplayName("forgotPassword - unknown email throws ResourceNotFoundException")
    void forgotPassword_unknownEmail_throws() {
        when(userRepository.findByEmail("ghost@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passwordResetService.forgotPassword("ghost@test.com"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("No account found");
    }

    @Test
    @DisplayName("resetPassword - valid token updates password")
    void resetPassword_success() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token("valid-token").user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(20))
                .used(false).build();

        when(tokenRepository.findByToken("valid-token")).thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode("newpass123")).thenReturn("newEncoded");
        when(userRepository.save(user)).thenReturn(user);
        when(tokenRepository.save(resetToken)).thenReturn(resetToken);

        passwordResetService.resetPassword("valid-token", "newpass123");

        assertThat(user.getPassword()).isEqualTo("newEncoded");
        assertThat(resetToken.isUsed()).isTrue();
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("resetPassword - invalid token throws CustomException")
    void resetPassword_invalidToken_throws() {
        when(tokenRepository.findByToken("bad-token")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> passwordResetService.resetPassword("bad-token", "pass"))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("Invalid reset token");
    }

    @Test
    @DisplayName("resetPassword - already used token throws CustomException")
    void resetPassword_usedToken_throws() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token("used-token").user(user)
                .expiresAt(LocalDateTime.now().plusMinutes(20))
                .used(true).build();

        when(tokenRepository.findByToken("used-token")).thenReturn(Optional.of(resetToken));

        assertThatThrownBy(() -> passwordResetService.resetPassword("used-token", "pass"))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("already been used");
    }

    @Test
    @DisplayName("resetPassword - expired token throws CustomException")
    void resetPassword_expiredToken_throws() {
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token("expired-token").user(user)
                .expiresAt(LocalDateTime.now().minusMinutes(5)) // already expired
                .used(false).build();

        when(tokenRepository.findByToken("expired-token")).thenReturn(Optional.of(resetToken));

        assertThatThrownBy(() -> passwordResetService.resetPassword("expired-token", "pass"))
                .isInstanceOf(CustomException.class)
                .hasMessageContaining("expired");
    }
}
