package com.app.demo.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.app.demo.dto.TaskDTO;
import com.app.demo.entity.ProjectModule;
import com.app.demo.entity.Task;
import com.app.demo.entity.User;
import com.app.demo.entity.Enums.TaskStatus;
import com.app.demo.repository.TaskRepository;
import com.app.demo.repository.ProjectModuleRepository;
import com.app.demo.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectModuleRepository moduleRepository;

    @Autowired
    private UserRepository userRepository;

    // ===== CRÉER UNE TÂCHE =====
    
    public Task createTask(Task task) {
        System.out.println("📝 === CRÉATION D'UNE TÂCHE ===");
        System.out.println("📝 Titre: " + task.getTitle());
        
        // ⭐⭐⭐ CHARGER L'UTILISATEUR DEPUIS LA BASE ⭐⭐⭐
        if (task.getAssignedTo() != null && task.getAssignedTo().getId() != null) {
            Long userId = task.getAssignedTo().getId();
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                task.setAssignedTo(user);
                System.out.println("✅ Utilisateur chargé: " + user.getFirstName() + " " + user.getLastName());
            } else {
                System.out.println("⚠️ Utilisateur non trouvé ID: " + userId);
                task.setAssignedTo(null);
            }
        }
        
        // ⭐⭐⭐ CHARGER LE MODULE DEPUIS LA BASE ⭐⭐⭐
        if (task.getModule() != null && task.getModule().getId() != null) {
            Long moduleId = task.getModule().getId();
            ProjectModule module = moduleRepository.findById(moduleId).orElse(null);
            if (module != null) {
                task.setModule(module);
                System.out.println("✅ Module chargé: " + module.getName());
            } else {
                System.out.println("⚠️ Module non trouvé ID: " + moduleId);
                task.setModule(null);
            }
        }
        
        task.setCreatedAt(java.time.LocalDateTime.now());
        task.setUpdatedAt(java.time.LocalDateTime.now());
        
        Task savedTask = taskRepository.save(task);
        System.out.println("✅ Tâche créée avec ID: " + savedTask.getId());
        return savedTask;
    }

    // ===== RÉCUPÉRER LES TÂCHES =====
    
    public List<TaskDTO> getAllTasks() {
        List<Task> tasks = taskRepository.findAll();
        List<TaskDTO> taskDTOs = new ArrayList<>();
        
        for (Task task : tasks) {
            taskDTOs.add(convertToDTO(task));
        }
        
        return taskDTOs;
    }

    public TaskDTO getTaskById(Long id) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) {
            return null;
        }
        return convertToDTO(task);
    }

    public List<TaskDTO> getTasksByModule(Long moduleId) {
        List<Task> tasks = taskRepository.findByModuleId(moduleId);
        List<TaskDTO> taskDTOs = new ArrayList<>();
        
        for (Task task : tasks) {
            taskDTOs.add(convertToDTO(task));
        }
        
        return taskDTOs;
    }

    public List<TaskDTO> getTasksByUser(Long userId) {
        List<Task> tasks = taskRepository.findByAssignedToId(userId);
        List<TaskDTO> taskDTOs = new ArrayList<>();
        
        for (Task task : tasks) {
            taskDTOs.add(convertToDTO(task));
        }
        
        return taskDTOs;
    }

    // ===== METTRE À JOUR =====
    
    public Task updateTask(Long id, Task taskDetails) {
        Task existingTask = taskRepository.findById(id).orElse(null);

        if (existingTask != null) {
            existingTask.setTitle(taskDetails.getTitle());
            existingTask.setDescription(taskDetails.getDescription());
            existingTask.setStatus(taskDetails.getStatus());
            existingTask.setPriority(taskDetails.getPriority());
            existingTask.setDueDate(taskDetails.getDueDate());

            // Charger le module
            if (taskDetails.getModule() != null && taskDetails.getModule().getId() != null) {
                Long moduleId = taskDetails.getModule().getId();
                ProjectModule module = moduleRepository.findById(moduleId).orElse(null);
                if (module != null) {
                    existingTask.setModule(module);
                }
            }
            
            // Charger l'utilisateur
            if (taskDetails.getAssignedTo() != null && taskDetails.getAssignedTo().getId() != null) {
                Long userId = taskDetails.getAssignedTo().getId();
                User user = userRepository.findById(userId).orElse(null);
                if (user != null) {
                    existingTask.setAssignedTo(user);
                }
            }

            existingTask.setUpdatedAt(java.time.LocalDateTime.now());
            return taskRepository.save(existingTask);
        }

        return null;
    }

    // ===== SUPPRIMER =====
    
    public boolean deleteTask(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // ===== CHANGER LE STATUT =====
    
    public Task changeTaskStatus(Long id, TaskStatus newStatus) {
        Task task = taskRepository.findById(id).orElse(null);

        if (task != null) {
            task.setStatus(newStatus);
            task.setUpdatedAt(java.time.LocalDateTime.now());
            return taskRepository.save(task);
        }

        return null;
    }

    // ===== ASSIGNER UN UTILISATEUR =====
    
    public Task assignTaskToUser(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);

        if (task != null && user != null) {
            task.setAssignedTo(user);
            task.setUpdatedAt(java.time.LocalDateTime.now());
            return taskRepository.save(task);
        }

        return null;
    }

    // ===== CONVERTIR TASK EN TASKDTO =====
    
    private TaskDTO convertToDTO(Task task) {
        TaskDTO dto = new TaskDTO();
        dto.setId(task.getId());
        dto.setTitle(task.getTitle());
        dto.setDescription(task.getDescription());
        dto.setStatus(task.getStatus());
        dto.setPriority(task.getPriority());
        dto.setDueDate(task.getDueDate());
        dto.setCreatedAt(task.getCreatedAt());
        dto.setUpdatedAt(task.getUpdatedAt());
        
        // Informations de l'utilisateur assigné
        if (task.getAssignedTo() != null) {
            User user = task.getAssignedTo();
            dto.setAssignedToId(user.getId());
            dto.setAssignedToName(user.getFirstName() + " " + user.getLastName());
            dto.setAssignedToEmail(user.getEmail());
        }
        
        // Informations du module
        if (task.getModule() != null) {
            ProjectModule module = task.getModule();
            dto.setModuleId(module.getId());
            dto.setModuleName(module.getName());
            
            if (module.getProject() != null) {
                dto.setProjectId(module.getProject().getId());
                dto.setProjectName(module.getProject().getName());
            }
        }
        
        return dto;
    }
}