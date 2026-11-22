package com.familytree.service;

import com.familytree.model.User;
import com.familytree.model.UserPermission;
import com.familytree.repository.UserPermissionRepository;
import com.familytree.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AuthorizationService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserPermissionRepository userPermissionRepository;

    /**
     * Vérifie si l'utilisateur a le droit d'accéder à un nœud spécifique (rootNodeId)
     */
    public boolean hasAccessToNode(Long userId, Long rootNodeId) {
        // Récupérer les permissions de l'utilisateur
        List<UserPermission> permissions = userPermissionRepository.findByUser_Id(userId);

        // Pour chaque permission de l'utilisateur, vérifier si elle inclut le rootNodeId
        for (UserPermission permission : permissions) {
            if (permission.getRootNodeId() != null &&
                permission.getRootNodeId().equals(rootNodeId)) {
                return true;
            }
        }

        return false;
    }
    
    /**
     * Vérifie si l'utilisateur est un administrateur
     */
    public boolean isAdmin(User user) {
        if (user != null && user.getRoles() != null) {
            return user.getRoles().stream()
                    .anyMatch(role -> "ADMIN".equals(role.getName()));
        }
        return false;
    }
    
    /**
     * Vérifie si l'utilisateur est un coordinateur avec accès à une sous-arborescence
     */
    public boolean isCoordinator(User user) {
        if (user != null && user.getRoles() != null) {
            return user.getRoles().stream()
                    .anyMatch(role -> "CORDO".equals(role.getName()));
        }
        return false;
    }

    /**
     * Vérifie si l'utilisateur est un simple utilisateur avec accès en lecture seule
     */
    public boolean isViewer(User user) {
        if (user != null && user.getRoles() != null) {
            return user.getRoles().stream()
                    .anyMatch(role -> "VIEWER".equals(role.getName()));
        }
        return false;
    }

    /**
     * Récupère le rootNodeId associé à un utilisateur coordinateur
     */
    public Long getCoordinatorRootNodeId(User user) {
        Optional<UserPermission> permissionOpt = userPermissionRepository.findByUser_IdAndPermissionType(
            user.getId(), "CORDO");
        if (permissionOpt.isPresent()) {
            return permissionOpt.get().getRootNodeId();
        }
        return null;
    }

    /**
     * Récupère le rootNodeId associé à un utilisateur viewer
     */
    public Long getViewerRootNodeId(User user) {
        Optional<UserPermission> permissionOpt = userPermissionRepository.findByUser_IdAndPermissionType(
            user.getId(), "VIEWER");
        if (permissionOpt.isPresent()) {
            return permissionOpt.get().getRootNodeId();
        }
        return null;
    }

    /**
     * Ajoute une permission à un utilisateur
     */
    public UserPermission addUserPermission(Long userId, Long rootNodeId, String permissionType) {
        // Créer une nouvelle permission
        UserPermission newPermission = new UserPermission();
        // On devrait récupérer l'utilisateur mais pour le moment on laisse comme ça
        newPermission.setRootNodeId(rootNodeId);
        newPermission.setPermissionType(permissionType);

        return userPermissionRepository.save(newPermission);
    }
}
