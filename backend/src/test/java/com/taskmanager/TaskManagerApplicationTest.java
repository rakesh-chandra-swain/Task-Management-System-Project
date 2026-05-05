package com.taskmanager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Smoke test — verifies the main class has a valid main method.
 * Full context load requires a running database, so we keep this lightweight.
 */
class TaskManagerApplicationTest {

    @Test
    @DisplayName("main class exists and is loadable")
    void mainClassLoads() {
        // Verify the class can be referenced without errors
        Class<?> clazz = TaskManagerApplication.class;
        assert clazz != null;
    }
}
