package com.app.demo.dto;

import com.app.demo.entity.Enums.TaskPriority;
import com.app.demo.entity.Enums.TaskStatus;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TaskDTO {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private LocalDate dueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Informations de l'utilisateur assigné
    private Long assignedToId;
    private String assignedToName;
    private String assignedToEmail;
    
    // Informations du module
    private Long moduleId;
    private String moduleName;
    
    // Informations du projet
    private Long projectId;
    private String projectName;
}