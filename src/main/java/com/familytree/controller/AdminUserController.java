package com.familytree.controller;

import com.familytree.dto.UserDTO;
import com.familytree.model.User;
import com.familytree.model.Role;
import com.familytree.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    
    @Autowired
    private UserRepository userRepository;

    /**
     * Liste des utilisateurs (page d'accueil de la gestion des utilisateurs)
     */
    @GetMapping
    public String usersList(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        model.addAttribute("title", "Gestion des Utilisateurs");
        
        // Récupérer tous les utilisateurs
        List<User> allUsers = userRepository.findAll();
        model.addAttribute("users", allUsers);
        
        return "admin/users";
    }

    /**
     * Afficher le formulaire de création/modification d'un utilisateur
     */
    @GetMapping("/form")
    public String showUserForm(Model model, Authentication authentication, 
                              @RequestParam(value = "id", required = false) Long id) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        UserDTO userDTO = new UserDTO();
        
        // Si un ID est fourni, charger l'utilisateur existant pour modification
        if (id != null) {
            Optional<User> optionalUser = userRepository.findById(id);
            if (optionalUser.isPresent()) {
                User existingUser = optionalUser.get();
                
                userDTO.setUsername(existingUser.getUsername());
                // Ne pas afficher le mot de passe existant - on laisse vide dans le formulaire
                userDTO.setEnabled(existingUser.getEnabled());
                userDTO.setMustChangePassword(existingUser.getMustChangePassword());
                userDTO.setRootNodeId(existingUser.getRootNodeId());
                
                if (existingUser.getRoles() != null) {
                    Set<String> roleNames = new HashSet<>();
                    for (Role role : existingUser.getRoles()) {
                        roleNames.add(role.getName());
                    }
                    userDTO.setRoles(roleNames);
                } else {
                    userDTO.setRoles(new HashSet<>());  // Éviter null
                }
            }
        } else {
            userDTO.setRoles(new HashSet<>());  // Éviter null pour création nouvelle
        }
        
        model.addAttribute("user", userDTO);
        return "admin/user-form";
    }

    /**
     * Créer ou mettre à jour un utilisateur
     */
    @PostMapping("/save")
    public String saveUser(Model model, 
                          Authentication authentication,
                          @ModelAttribute UserDTO userDTO,
                          @RequestParam(value = "password", required = false) String newPassword,
                          @RequestParam(value = "passwordConfirm", required = false) String passwordConfirm) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            // Si c'est une modification, récupérer l'entité existante
            Long userId = userDTO.getId();
            User existingUser;
            
            if (userId != null) {
                existingUser = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            } else {
                // Création d'un nouvel utilisateur
                existingUser = new User();
            }
            
            // Mettre à jour les champs depuis le DTO
            existingUser.setUsername(userDTO.getUsername());
            existingUser.setEnabled(userDTO.getEnabled() != null && userDTO.getEnabled());
            existingUser.setMustChangePassword(userDTO.getMustChangePassword());
            existingUser.setRootNodeId(userDTO.getRootNodeId());
            
            // Créer les rôles depuis les noms dans le DTO
            Set<Role> roles = new HashSet<>();
            if (userDTO.getRoles() != null) {
                for (String roleName : userDTO.getRoles()) {
                    Role role = new Role(roleName);
                    roles.add(role);
                }
            }
            existingUser.setRoles(roles);
            
            // Mot de passe - soit nouveau, soit hashé par défaut
            String finalPassword;
            if (newPassword != null && !newPassword.isEmpty()) {
                if (!newPassword.equals(passwordConfirm)) {
                    model.addAttribute("error", "Les mots de passe ne correspondent pas.");
                    return "redirect:/admin/users/form?id=" + userId;
                }
                existingUser.setPassword(newPassword);  // Sera hashé par le service
                finalPassword = newPassword;
            } else if (existingUser.getMustChangePassword()) {
                // Utilisateur doit changer son mot de passe à la première connexion
                finalPassword = "password123!";  // Mot de passe temporaire
            } else {
                finalPassword = existingUser.getPassword();  // Garder le mot de passe existant
            }
            
            // Sauvegarder l'utilisateur
            userRepository.save(existingUser);
            
        } catch (Exception e) {
            Long currentUserId = userDTO.getId() != null ? userDTO.getId() : 0L;
            model.addAttribute("error", "Erreur lors de la sauvegarde : " + e.getMessage());
            return "redirect:/admin/users/form?id=" + currentUserId;
        }

        return "redirect:/admin/users";
    }

    /**
     * Supprimer un utilisateur
     */
    @GetMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id, Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Vérifier que ce n'est pas le dernier admin
            boolean isOnlyAdmin = userRepository.findAll().stream()
                .filter(u -> u.getRoles() != null && u.getRoles().stream().anyMatch(r -> "ADMIN".equals(r.getName())))
                .count() == 1L;
            
            // Vérifier si c'est le seul ADMIN
            boolean isAdmin = false;
            if (user.getRoles() != null && !user.getRoles().isEmpty()) {
                String userRoleName = user.getRoles().stream()
                    .map(Role::getName)
                    .findFirst()
                    .orElse(null);
                isAdmin = "ADMIN".equals(userRoleName);
            }
            
            if (isOnlyAdmin && isAdmin) {
                model.addAttribute("error", "Impossible de supprimer le dernier administrateur.");
                return "redirect:/admin/users";
            }
            
            userRepository.deleteById(id);
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la suppression : " + e.getMessage());
        }

        return "redirect:/admin/users";
    }
}