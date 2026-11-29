package com.familytree.dto;

import java.util.Set;

/**
 * DTO pour la transmission des données d'utilisateur via AJAX
 */
public class UserDTO {
    
    private Long id;
    private String username;
    private Boolean enabled;
    private Boolean mustChangePassword;
    private Set<String> roles;
    private Long rootNodeId;  // Pour périmètre CORDO/VIEWER
    
    // Constructors
    public UserDTO() {}

    public UserDTO(Long id, String username, Boolean enabled, 
                   Boolean mustChangePassword, Set<String> roles) {
        this.id = id;
        this.username = username;
        this.enabled = enabled;
        this.mustChangePassword = mustChangePassword;
        this.roles = roles;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }

    public Boolean getMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(Boolean mustChangePassword) { 
        this.mustChangePassword = mustChangePassword; 
    }

    public Set<String> getRoles() { return roles; }
    public void setRoles(Set<String> roles) { this.roles = roles; }

    public Long getRootNodeId() { return rootNodeId; }
    public void setRootNodeId(Long rootNodeId) { this.rootNodeId = rootNodeId; }
}