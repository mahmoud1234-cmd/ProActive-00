package com.app.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.app.demo.entity.Task;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByModuleId(Long moduleId);

    List<Task> findByAssignedToId(Long userId);
}
