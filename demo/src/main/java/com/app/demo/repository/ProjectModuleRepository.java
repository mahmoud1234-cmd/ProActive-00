package com.app.demo.repository;

import java.util.List;

import com.app.demo.entity.ProjectModule;
import org.springframework.data.jpa.repository.JpaRepository;


/**
 * ProjectModuleRepository
 */
public interface ProjectModuleRepository extends JpaRepository<ProjectModule, Long> {
    List<ProjectModule> findByProjectId(Long projectId);
        

}
