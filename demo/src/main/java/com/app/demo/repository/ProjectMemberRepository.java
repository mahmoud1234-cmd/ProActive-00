package com.app.demo.repository;

import com.app.demo.entity.ProjectMember;
import com.app.demo.entity.Enums.ProjectRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember, Long> {

    // Trouver tous les membres d'un projet
    List<ProjectMember> findByProjectId(Long projectId);

    // Trouver tous les projets d'un utilisateur
    List<ProjectMember> findByUserId(Long userId);

    // Trouver un membre spécifique
    Optional<ProjectMember> findByProjectIdAndUserId(Long projectId, Long userId);

    // Trouver les membres par rôle
    List<ProjectMember> findByProjectIdAndRole(Long projectId, ProjectRole role);

    // Vérifier si un utilisateur est membre d'un projet
    boolean existsByProjectIdAndUserId(Long projectId, Long userId);

    // Supprimer un membre
    void deleteByProjectIdAndUserId(Long projectId, Long userId);
}