package com.app.demo.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.app.demo.entity.Enums.ProjectMethodology;
import com.app.demo.entity.Enums.ProjectPriority;
import com.app.demo.entity.Enums.ProjectStatus;
import com.app.demo.entity.Enums.ProjectType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Entity
@Table(name = "project")
@Data
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    private String description;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    private ProjectStatus status;

    @Enumerated(EnumType.STRING)
    private ProjectPriority priority;

    @Enumerated(EnumType.STRING)
    private ProjectType type;

    @Enumerated(EnumType.STRING)
    private ProjectMethodology methodology;

    private String tools;
    private Double budget;

    @Column(name = "progress_pct")
    private Integer progressPct;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // ⭐ SUPPRIMER @JsonManagedReference
    // ⭐ AJOUTER @JsonIgnore
    @JsonIgnore
    @OneToMany(mappedBy = "project")
    private List<ProjectModule> modules = new ArrayList<>();
    
    // ⭐ AJOUTER @JsonIgnore
    @JsonIgnore
    @ManyToMany(mappedBy = "projects")
    private List<User> users = new ArrayList<>();
}