package com.familytree.model;

import jakarta.persistence.*;

@Entity
@Table(name = "roles")
public class Role {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true, nullable = false)
    private String name;
    
    // Valeurs constants pour les rôles
    public static final String ADMIN = "ADMIN";
    public static final String CORDO = "CORDO";
    public static final String VIEWER = "VIEWER";

    // Champ rootNodeId pour gérer le périmètre des rôles CORDO et VIEWER
    // Null pour ADMIN (accès global), valeur pour CORDO/VIEWER (périmètre hiérarchique)
    @Column(name = "root_node_id")
    private Long rootNodeId;

    // Constructors
    public Role() {}
    
    public Role(String name) {
        this.name = name;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }

    // Nouveau champ rootNodeId
    public Long getRootNodeId() {
        return rootNodeId;
    }

    public void setRootNodeId(Long rootNodeId) {
        this.rootNodeId = rootNodeId;
    }
}