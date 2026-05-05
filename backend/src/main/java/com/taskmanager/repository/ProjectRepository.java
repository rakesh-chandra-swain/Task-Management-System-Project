package com.taskmanager.repository;

import com.taskmanager.entity.Project;
import com.taskmanager.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
    List<Project> findByCreatedBy(User user);

    @Query("SELECT p FROM Project p JOIN p.members m WHERE m.user = :user")
    List<Project> findProjectsByMember(User user);

    @Query("SELECT p FROM Project p WHERE p.createdBy = :user OR EXISTS (SELECT m FROM ProjectMember m WHERE m.project = p AND m.user = :user)")
    List<Project> findAllAccessibleByUser(User user);
}
