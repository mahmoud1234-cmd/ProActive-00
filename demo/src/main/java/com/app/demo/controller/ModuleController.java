package com.app.demo.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
 import org.springframework.web.bind.annotation.RestController;

import com.app.demo.entity.ProjectModule;
import com.app.demo.service.ModuleService;

@RestController
@RequestMapping("/api/modules")
@CrossOrigin(origins = "http://localhost:4200")
public class ModuleController {
    
    @Autowired
    private ModuleService moduleService;
    
    // GET - Récupérer tous les modules
    @GetMapping
    public List<ProjectModule> getAllModules() {
        return moduleService.getAllModules();
    }
    
    // GET - Récupérer un module par ID
    @GetMapping("/{id}")
    public ProjectModule getModuleById(@PathVariable Long id) {
        return moduleService.getModuleById(id);
    }
    
    // GET - Récupérer les modules d'un projet
    @GetMapping("/project/{projectId}")
    public List<ProjectModule> getModulesByProject(@PathVariable Long projectId) {
        return moduleService.getModulesByProject(projectId);
    }
    
    // POST - Créer un module dans un projet
    @PostMapping("/project/{projectId}")
     public ProjectModule createModule(@RequestBody ProjectModule module, 
                                       @PathVariable Long projectId) {
        return moduleService.createModule(module, projectId);
    }
    
    // PUT - Mettre à jour un module
    @PutMapping("/{id}")
    public ProjectModule updateModule(@PathVariable Long id, 
                                       @RequestBody ProjectModule module) {
        return moduleService.updateModule(id, module);
    }
    
    // DELETE - Supprimer un module
    @DeleteMapping("/{id}")
     public void deleteModule(@PathVariable Long id) {
        moduleService.deleteModule(id);
    }
    
    // GET - Calculer la progression effective d'un module
    @GetMapping("/{id}/effective-progress")
    public Map<String, Object> getEffectiveProgress(@PathVariable Long id) {
        int progress = moduleService.calculateEffectiveProgress(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("moduleId", id);
        response.put("effectiveProgress", progress);
        
        return response;
    }
}