package com.familytree.service.permission;

import com.familytree.model.User;
import com.familytree.model.Role;
import com.familytree.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Service simplifié de gestion des permissions basé uniquement sur les rôles.
 */
@Service
public class PermissionService {

    @Autowired
    private UserRepository userRepository;

    /**
     * Vérifie si un utilisateur peut accéder à une personne spécifique
     */
    public boolean hasPermissionToPerson(User user, Long personId) {
        if (user == null || personId == null) {
            return false;
        }

        // ADMIN a accès global
        for (Role role : user.getRoles()) {
            if ("ADMIN".equals(role.getName())) {
                return true;
            }
        }

        // Pour VIEWER/CORDO, on vérifie si la personne est dans leur sous-arborescence
        // Cette logique sera gérée par AuthorizationService
        return false;
    }

    /**
     * Vérifie si un utilisateur peut créer une nouvelle personne
     */
    public boolean canCreatePerson(User user) {
        if (user == null) {
            return false;
        }

        // ADMIN et CORDO peuvent créer des personnes
        for (Role role : user.getRoles()) {
            if ("ADMIN".equals(role.getName()) || "CORDO".equals(role.getName())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Vérifie si un utilisateur peut modifier une personne
     */
    public boolean canModifyPerson(User user, Long personId) {
        if (user == null || personId == null) {
            return false;
        }

        // ADMIN a accès global
        for (Role role : user.getRoles()) {
            if ("ADMIN".equals(role.getName())) {
                return true;
            }
        }

        return false;
    }

    /**
     * Vérifie si un utilisateur peut supprimer une personne
     */
    public boolean canDeletePerson(User user, Long personId) {
        if (user == null || personId == null) {
            return false;
        }

        // ADMIN a accès global
        for (Role role : user.getRoles()) {
            if ("ADMIN".equals(role.getName())) {
                return true;
            }
        }

        return false;
    }
}