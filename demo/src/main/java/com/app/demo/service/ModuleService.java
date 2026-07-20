package com.app.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.app.demo.entity.Project;
import com.app.demo.entity.ProjectModule;
import com.app.demo.entity.Task;
import com.app.demo.entity.Enums.TaskStatus;
import com.app.demo.repository.ProjectModuleRepository;
import com.app.demo.repository.ProjectRepository;

@Service
public class ModuleService {

    @Autowired
    private ProjectModuleRepository moduleRepository;

    @Autowired
    private ProjectRepository projectRepository;

    // Créer un module
    public ProjectModule createModule(ProjectModule module, Long projectId) {
        Project project = projectRepository.findById(projectId).orElse(null);

        if (project != null) {
            module.setProject(project);
            return moduleRepository.save(module);
        }

        return null;
    }

    // Récupérer tous les modules
    public List<ProjectModule> getAllModules() {
        return moduleRepository.findAll();
    }

    // Récupérer un module par ID
    public ProjectModule getModuleById(Long id) {
        return moduleRepository.findById(id).orElse(null);
    }

    // Récupérer les modules d'un projet
    public List<ProjectModule> getModulesByProject(Long projectId) {
        return moduleRepository.findByProjectId(projectId);
    }

    // Mettre à jour un module
    public ProjectModule updateModule(Long id, ProjectModule moduleDetails) {
        ProjectModule existingModule = moduleRepository.findById(id).orElse(null);

        if (existingModule != null) {
            existingModule.setName(moduleDetails.getName());
            existingModule.setDescription(moduleDetails.getDescription());
            existingModule.setProgressPct(moduleDetails.getProgressPct());
            existingModule.setSortOrder(moduleDetails.getSortOrder());

            return moduleRepository.save(existingModule);
        }

        return null;
    }

    // Supprimer un module
    public boolean deleteModule(Long id) {
        if (moduleRepository.existsById(id)) {
            moduleRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // Calculer la progression effective d'un module basée sur ses tâches
    public int calculateEffectiveProgress(Long moduleId) {
        ProjectModule module = moduleRepository.findById(moduleId).orElse(null);

        if (module == null) {
            return 0;
        }

        List<Task> tasks = module.getTasks();

        if (tasks.isEmpty()) {
            return 0;
        }

        int completedTasks = 0;
        int totalTasks = tasks.size();

        for (Task task : tasks) {
            if (task.getStatus() == TaskStatus.TERMINE) {
                completedTasks = completedTasks + 1;
            }
        }

        int progress = (completedTasks * 100) / totalTasks;
        module.setProgressPct(progress);
        moduleRepository.save(module);

        return progress;
    }
}
