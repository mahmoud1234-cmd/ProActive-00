package com.app.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.app.demo.entity.Project;
import com.app.demo.entity.ProjectMember;
import com.app.demo.entity.Enums.ProjectRole;
import com.app.demo.entity.Enums.ProjectStatus;
import com.app.demo.service.ProjectService;

@RestController
@RequestMapping("/api/projects")
@CrossOrigin(origins = "http://localhost:4200")

public class ProjectController {

    @Autowired
    private ProjectService projectService;

    @GetMapping
    public List<Project> getAllProjects() {
        return projectService.getAllProjects();
    }
    
    // GET - Récupérer un projet par ID
    @GetMapping("/{id}")
    public Project getProjectById(@PathVariable Long id) {
        return projectService.getProjectById(id);
    }
    
    // POST - Créer un projet
    @PostMapping
     public Project createProject(@RequestBody Project project) {
        return projectService.createProject(project);
    }
    
    // PUT - Mettre à jour un projet
    @PutMapping("/{id}")
    public Project updateProject(@PathVariable Long id, @RequestBody Project project) {
        return projectService.updateProject(id, project);
    }
    
    // DELETE - Supprimer un projet
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
    }
    
    // GET - Calculer la progression d'un projet
    @GetMapping("/{id}/progress")
    public Map<String, Object> getProjectProgress(@PathVariable Long id) {
        int progress = projectService.calculateProjectProgress(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("projectId", id);
        response.put("progress", progress);
        
        return response;
    }
    
    // GET - Récupérer les projets par statut
    @GetMapping("/status/{status}")
    public List<Project> getProjectsByStatus(@PathVariable ProjectStatus status) {
        return projectService.getProjectsByStatus(status);
    }
    
    // GET - Récupérer les projets actifs
    @GetMapping("/active")
    public List<Project> getActiveProjects() {
        return projectService.getActiveProjects();
    }
    // ===== GESTION DES MEMBRES =====

    /**
     * Ajouter un membre au projet
     */
    @PostMapping("/{projectId}/members/{userId}")
     public ProjectMember addMember(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            @RequestParam ProjectRole role) {
        return projectService.addMember(projectId, userId, role);
    }

    /**
     * Récupérer tous les membres d'un projet
     */
    @GetMapping("/{projectId}/members")
    public List<ProjectMember> getProjectMembers(@PathVariable Long projectId) {
        return projectService.getProjectMembers(projectId);
    }

    /**
     * Changer le rôle d'un membre
     */
    @PatchMapping("/{projectId}/members/{userId}/role")
    public ProjectMember updateMemberRole(
            @PathVariable Long projectId,
            @PathVariable Long userId,
            @RequestParam ProjectRole role) {
        return projectService.updateMemberRole(projectId, userId, role);
    }

    /**
     * Retirer un membre du projet
     */
    @DeleteMapping("/{projectId}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(
            @PathVariable Long projectId,
            @PathVariable Long userId) {
        projectService.removeMember(projectId, userId);
    }
}