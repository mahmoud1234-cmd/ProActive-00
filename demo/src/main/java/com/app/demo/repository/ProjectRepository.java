package com.app.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.app.demo.entity.Project;
import com.app.demo.entity.Enums.ProjectStatus;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByStatus(ProjectStatus status);

    @Query("SELECT p FROM Project p WHERE p.progressPct < 100")
    List<Project> findActiveProjects();
}
