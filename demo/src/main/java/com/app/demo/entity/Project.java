package com.app.demo.entity;

import jakarta.persistence.Column;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.app.demo.entity.Enums.ProjectMethodology;
import com.app.demo.entity.Enums.ProjectPriority;
import com.app.demo.entity.Enums.ProjectStatus;
import com.app.demo.entity.Enums.ProjectType;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
 
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Data;
import jakarta.persistence.Table;
 
@Entity
@Table(name = "project")
@Data
public class Project {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
     Long id;
     String name;
     String description;
     @Column(name = "start_date")
     LocalDate startDate;
     @Column(name = "end_date")
     LocalDate endDate;
     @Enumerated(EnumType.STRING)
    ProjectStatus status;
    @Enumerated(EnumType.STRING)
    ProjectPriority priority;
    @Enumerated(EnumType.STRING)
    ProjectType type;
    @Enumerated(EnumType.STRING)
    ProjectMethodology methodology;
    String tools ;
    Double budget;

    @Column(name = "progress_pct")
    Integer progressPct;
    @Column(name = "created_at")
    LocalDateTime createdAt;

    @Column(name = "updated_at")
    LocalDateTime updatedAt;
    
     @OneToMany(mappedBy = "project")
    private List<ProjectModule> modules = new ArrayList<>();




    
}
