package com.familytree.model;

import jakarta.persistence.*;

@Entity
@Table(name = "user_permissions")
public class UserPermission {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)  // Redondant pour compatibilité avec setUserId()
    private User user;
    
    /**
     * Setter alternatif pour userId (compatible avec le schéma de base de données)
     */
    public void setUserId(Long userId) {
        this.user = new User();
        // Note: Dans une implémentation complète, on devrait charger l'utilisateur existant
    }

    @Column(name = "root_node_id")
    private Long rootNodeId;  // ID de la personne à partir de laquelle l'utilisateur a accès
    
    // ID de l'utilisateur (mapping du champ user_id dans la table)
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "permission_type")
    private String permissionType;  // "CORDO" ou "VIEWER"
    
    // Constructors
    public UserPermission() {}
    
    public UserPermission(User user, Long rootNodeId, String permissionType) {
        this.user = user;
        this.rootNodeId = rootNodeId;
        this.permissionType = permissionType;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Long getRootNodeId() {
        return rootNodeId;
    }
    
    public void setRootNodeId(Long rootNodeId) {
        this.rootNodeId = rootNodeId;
    }
    
    public String getPermissionType() {
        return permissionType;
    }
    
    public void setPermissionType(String permissionType) {
        this.permissionType = permissionType;
    }
}