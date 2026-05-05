package com.taskmanager.service;

public interface PasswordResetService {
    /**
     * Generates a reset token for the given email.
     * Returns the token (in production this would be emailed to the user).
     */
    String forgotPassword(String email);

    /**
     * Validates the token and updates the user's password.
     */
    void resetPassword(String token, String newPassword);
}
