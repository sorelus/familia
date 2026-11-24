package com.familytree.service;

import com.familytree.model.Person;
import com.familytree.model.User;
import com.familytree.model.FamilyLink;
import com.familytree.model.UserPermission;
import com.familytree.repository.UserPermissionRepository;
import com.familytree.repository.UserRepository;
import com.familytree.repository.FamilyLinkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
public class AuthorizationService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private UserPermissionRepository userPermissionRepository;

    // Injection de FamilyLinkRepository pour récupérer les enfants
    @Autowired
    private FamilyLinkRepository familyLinkRepository;

    /**
     * Vérifie si l'utilisateur a le droit d'accéder à un nœud spécifique (rootNodeId)
     * Vérification systématique côté serveur pour éviter IDOR
     */
    public boolean hasAccessToNode(Long userId, Long rootNodeId) {
        // Récupérer les permissions de l'utilisateur
        List<UserPermission> permissions = userPermissionRepository.findByUser_Id(userId);

        // Pour chaque permission de l'utilisateur, vérifier si elle inclut le rootNodeId
        for (UserPermission permission : permissions) {
            if (permission.getPermissionType().equals("ADMIN")) {
                return true;  // ADMIN a accès à tout
            }
            
            Long permissionRootNodeId = permission.getRootNodeId();
            
            // Vérifier si le nœud cible est dans la sous-arborescence du rootNodeId de la permission
            if (permissionRootNodeId != null && isNodeInSubtree(permissionRootNodeId, rootNodeId)) {
                return true;
            }
        }

        return false;
    }
    
    /**
     * Vérifie si un nœud est dans la sous-arborescence d'un autre nœud
     */
    private boolean isNodeInSubtree(Long rootNodeId, Long targetNodeId) {
        if (rootNodeId.equals(targetNodeId)) {
            return true;
        }
        
        // Récupérer tous les enfants du root et vérifier récursivement
        try {
            List<com.familytree.model.Person> children = getChildrenOfPerson(rootNodeId);
            for (com.familytree.model.Person child : children) {
                if (child.getId().equals(targetNodeId)) {
                    return true;
                }
                if (isNodeInSubtree(child.getId(), targetNodeId)) {
                    return true;
                }
            }
        } catch (Exception e) {
            // Si le nœud racine n'existe pas, retourner false
            return false;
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
        newPermission.setUser(new User());  // Temporaire - sera mis à jour après save
        newPermission.setUserId(userId);
        newPermission.setRootNodeId(rootNodeId);
        newPermission.setPermissionType(permissionType);

        return userPermissionRepository.save(newPermission);
    }

    /**
     * Récupère les enfants d'une personne (pour la vérification de sous-arborescence)
     */
    private List<Person> getChildrenOfPerson(Long motherId) {
        // Utiliser FamilyLinkRepository pour récupérer les liens mère-enfant
        return familyLinkRepository.findAllByMother_Id(motherId).stream()
            .map(link -> link.getChild())  // Le champ child est accessible via le getter
            .filter(Objects::nonNull)
            .toList();
    }
}
