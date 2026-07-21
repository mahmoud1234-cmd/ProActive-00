package com.app.demo.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.app.demo.dto.TaskDTO;
import com.app.demo.entity.Project;
import com.app.demo.entity.Task;
import com.app.demo.entity.User;
import com.app.demo.entity.Enums.TaskStatus;
import com.app.demo.service.ProjectService;
import com.app.demo.service.TaskService;
import com.app.demo.service.UserService;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "http://localhost:4200")
public class DashboardController {

    @Autowired
    private ProjectService projectService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private UserService userService;

    // GET - Statistiques du tableau de bord
    @GetMapping("/stats")
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // Nombre total de projets
        List<Project> allProjects = projectService.getAllProjects();
        stats.put("totalProjects", allProjects.size());

        // Nombre de projets actifs
        List<Project> activeProjects = projectService.getActiveProjects();
        stats.put("activeProjects", activeProjects.size());

        // Nombre total de tâches
        List<TaskDTO> allTasks = taskService.getAllTasks();
        stats.put("totalTasks", allTasks.size());

        // Nombre de tâches terminées
        int completedTasks = 0;
        for (TaskDTO task : allTasks) {
            if (task.getStatus() == TaskStatus.TERMINE) {
                completedTasks++;
            }
        }
        stats.put("completedTasks", completedTasks);

        // Nombre total d'utilisateurs
        List<User> allUsers = userService.getAllUsers();
        stats.put("totalUsers", allUsers.size());

        return stats;
    }

    // GET - Projets récents (5 derniers)
    @GetMapping("/recent-projects")
    public List<Project> getRecentProjects() {
        List<Project> allProjects = projectService.getAllProjects();
        List<Project> recentProjects = new ArrayList<>();

        int size = allProjects.size();
        int limit = size < 5 ? size : 5;

        for (int i = size - 1; i >= size - limit; i--) {
            recentProjects.add(allProjects.get(i));
        }

        return recentProjects;
    }
}
