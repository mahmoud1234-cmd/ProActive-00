package com.app.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    // Créer une tâche
    public Task createTask(Task task, Long moduleId, Long userId) {
        ProjectModule module = moduleRepository.findById(moduleId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);

        if (module != null && user != null) {
            task.setModule(module);
            task.setAssignedTo(user);
            return taskRepository.save(task);
        }

        return null;
    }
public Task createTask(Task task) {
        return taskRepository.save(task);
    }
    // Récupérer toutes les tâches
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    // Récupérer une tâche par ID
    public Task getTaskById(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    // Récupérer les tâches d'un module
    public List<Task> getTasksByModule(Long moduleId) {
        return taskRepository.findByModuleId(moduleId);
    }

    // Récupérer les tâches d'un utilisateur
    public List<Task> getTasksByUser(Long userId) {
        return taskRepository.findByAssignedToId(userId);
    }

    // Mettre à jour une tâche
    public Task updateTask(Long id, Task taskDetails) {
        Task existingTask = taskRepository.findById(id).orElse(null);

        if (existingTask != null) {
            existingTask.setTitle(taskDetails.getTitle());
            existingTask.setDescription(taskDetails.getDescription());
            existingTask.setStatus(taskDetails.getStatus());
            existingTask.setPriority(taskDetails.getPriority());
            existingTask.setDueDate(taskDetails.getDueDate());

            return taskRepository.save(existingTask);
        }

        return null;
    }

    // Supprimer une tâche
    public boolean deleteTask(Long id) {
        if (taskRepository.existsById(id)) {
            taskRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Changer le statut d'une tâche
    public Task changeTaskStatus(Long id, TaskStatus newStatus) {
        Task task = taskRepository.findById(id).orElse(null);

        if (task != null) {
            task.setStatus(newStatus);
            return taskRepository.save(task);
        }

        return null;
    }

    // Assigner une tâche à un utilisateur
    public Task assignTaskToUser(Long taskId, Long userId) {
        Task task = taskRepository.findById(taskId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);

        if (task != null && user != null) {
            task.setAssignedTo(user);
            return taskRepository.save(task);
        }

        return null;
    }
}
