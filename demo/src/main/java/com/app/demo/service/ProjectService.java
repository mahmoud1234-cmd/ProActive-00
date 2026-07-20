package com.app.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.app.demo.entity.Project;
import com.app.demo.entity.ProjectMember;
import com.app.demo.entity.ProjectModule;
import com.app.demo.entity.User;
import com.app.demo.entity.Enums.ProjectRole;
import com.app.demo.entity.Enums.ProjectStatus;
import com.app.demo.repository.ProjectMemberRepository;
import com.app.demo.repository.ProjectRepository;
import com.app.demo.repository.UserRepository;

@Service
public class ProjectService {

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProjectMemberRepository projectMemberRepository;

    @Autowired
    private ModuleService moduleService;

    // Créer un projet
    public Project createProject(Project project) {
        return projectRepository.save(project);
    }

    // Récupérer tous les projets
    public List<Project> getAllProjects() {
        return projectRepository.findAll();
    }

    // Récupérer un projet par ID
    public Project getProjectById(Long id) {
        return projectRepository.findById(id).orElse(null);
    }

    // Mettre à jour un projet
    public Project updateProject(Long id, Project projectDetails) {
        Project existingProject = projectRepository.findById(id).orElse(null);

        if (existingProject != null) {
            existingProject.setName(projectDetails.getName());
            existingProject.setDescription(projectDetails.getDescription());
            existingProject.setStartDate(projectDetails.getStartDate());
            existingProject.setEndDate(projectDetails.getEndDate());
            existingProject.setStatus(projectDetails.getStatus());
            existingProject.setPriority(projectDetails.getPriority());
            existingProject.setType(projectDetails.getType());
            existingProject.setMethodology(projectDetails.getMethodology());
            existingProject.setTools(projectDetails.getTools());
            existingProject.setBudget(projectDetails.getBudget());

            return projectRepository.save(existingProject);
        }

        return null;
    }

    // Supprimer un projet
    public boolean deleteProject(Long id) {
        if (projectRepository.existsById(id)) {
            projectRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Calculer la progression d'un projet (moyenne des modules)
    public int calculateProjectProgress(Long projectId) {
        Project project = projectRepository.findById(projectId).orElse(null);

        if (project == null) {
            return 0;
        }

        List<ProjectModule> modules = project.getModules();

        if (modules.isEmpty()) {
            return 0;
        }

        int totalProgress = 0;
        int moduleCount = modules.size();

        for (ProjectModule module : modules) {
            totalProgress = totalProgress + moduleService.calculateEffectiveProgress(module.getId());
        }

        int averageProgress = totalProgress / moduleCount;
        project.setProgressPct(averageProgress);
        projectRepository.save(project);

        return averageProgress;
    }

    // Récupérer les projets par statut
    public List<Project> getProjectsByStatus(ProjectStatus status) {
        return projectRepository.findByStatus(status);
    }

    // Récupérer les projets actifs (progression < 100%)
    public List<Project> getActiveProjects() {
        return projectRepository.findActiveProjects();
    }

    // ===== GESTION DES MEMBRES =====

    /**
     * Ajouter un membre au projet
     */
    public ProjectMember addMember(Long projectId, Long userId, ProjectRole role) {
        Project project = projectRepository.findById(projectId)
            .orElseThrow(() -> new RuntimeException("Projet non trouvé avec ID: " + projectId));

        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec ID: " + userId));

        // Vérifier si déjà membre
        if (projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new RuntimeException("Cet utilisateur est déjà membre du projet");
        }

        ProjectMember member = new ProjectMember();
        member.setProject(project);
        member.setUser(user);
        // ⭐ Convertir l'enum en String
        member.setRole(role.name());  // "OWNER", "MANAGER", "DEVELOPER", "TESTER", "USER"

        return projectMemberRepository.save(member);
    }

    /**
     * Récupérer tous les membres d'un projet
     */
    public List<ProjectMember> getProjectMembers(Long projectId) {
        return projectMemberRepository.findByProjectId(projectId);
    }

    /**
     * Changer le rôle d'un membre
     */
    public ProjectMember updateMemberRole(Long projectId, Long userId, ProjectRole newRole) {
        ProjectMember member = projectMemberRepository
            .findByProjectIdAndUserId(projectId, userId)
            .orElseThrow(() -> new RuntimeException("Membre non trouvé"));

        // ⭐ Convertir l'enum en String
        member.setRole(newRole.name());

        return projectMemberRepository.save(member);
    }

    /**
     * Retirer un membre du projet
     */
    public void removeMember(Long projectId, Long userId) {
        if (!projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
            throw new RuntimeException("Membre non trouvé");
        }
        projectMemberRepository.deleteByProjectIdAndUserId(projectId, userId);
    }

    /**
     * Assigner un projet à un utilisateur (méthode simplifiée)
     */
    public Project assignProjectToUser(Long projectId, Long userId) {
        Project project = projectRepository.findById(projectId).orElse(null);
        User user = userRepository.findById(userId).orElse(null);
        
        if (project == null || user == null) {
            return null;
        }
        
        // Ajouter l'utilisateur au projet
        addMember(projectId, userId, ProjectRole.USER);
        return project;
    }
}