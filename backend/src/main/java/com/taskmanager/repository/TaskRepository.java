package com.taskmanager.repository;

import com.taskmanager.entity.Task;
import com.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByProjectId(Long projectId);
    List<Task> findByAssignedTo(User user);
    List<Task> findByAssignedToAndStatus(User user, Task.Status status);
    List<Task> findByStatus(Task.Status status);
    long countByAssignedToAndStatus(User user, Task.Status status);
    List<Task> findByDueDateBeforeAndStatusNot(LocalDate date, Task.Status status);
}
