package com.app.demo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
 import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.demo.entity.Task;
import com.app.demo.entity.Enums.TaskStatus;
import com.app.demo.service.TaskService;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:4200")
public class TaskController {
    
    @Autowired
    private TaskService taskService;
    
    // GET - Récupérer toutes les tâches
    @GetMapping
    public List<Task> getAllTasks() {
        return taskService.getAllTasks();
    }
    
    // GET - Récupérer une tâche par ID
    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }
    
    // GET - Récupérer les tâches d'un module
    @GetMapping("/module/{moduleId}")
    public List<Task> getTasksByModule(@PathVariable Long moduleId) {
        return taskService.getTasksByModule(moduleId);
    }
    
    // GET - Récupérer les tâches d'un utilisateur
    @GetMapping("/user/{userId}")
    public List<Task> getTasksByUser(@PathVariable Long userId) {
        return taskService.getTasksByUser(userId);
    }
    
    // POST - Créer une tâche
    @PostMapping
    public Task createTask(@RequestBody Task task) {
        return taskService.createTask(task);
    }
    
    // PUT - Mettre à jour une tâche
    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id, @RequestBody Task task) {
        return taskService.updateTask(id, task);
    }
    
    // DELETE - Supprimer une tâche
    @DeleteMapping("/{id}")
     public void deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
    }
    
    // PATCH - Changer le statut d'une tâche
    @PatchMapping("/{id}/status")
    public Task changeTaskStatus(@PathVariable Long id, @RequestBody TaskStatus newStatus) {
        return taskService.changeTaskStatus(id, newStatus);
    }
    
    // PATCH - Assigner une tâche à un utilisateur
    @PatchMapping("/{taskId}/assign/{userId}")
    public Task assignTask(@PathVariable Long taskId, @PathVariable Long userId) {
        return taskService.assignTaskToUser(taskId, userId);
    }
}