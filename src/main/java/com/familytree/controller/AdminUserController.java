package com.familytree.controller;

import com.familytree.model.Role;
import com.familytree.model.User;
import com.familytree.repository.RoleRepository;
import com.familytree.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @GetMapping
    public String usersList(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("title", "Gestion des Utilisateurs");
        return "admin/users";
    }
    
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("title", "Créer un utilisateur");
        return "admin/user-form";
    }
    
    @PostMapping
    public String createUser(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam(required = false) Set<String> roles,
                           @RequestParam(required = false) Long rootNodeId,
                           Model model) {
        
        try {
            if (roles == null) {
                roles = new HashSet<>();
            }
            
            // Ajout du rôle par défaut si aucun n'est spécifié
            if (roles.isEmpty()) {
                roles.add("VIEWER");
            }
            
            // Création de l'utilisateur avec le rootNodeId si fourni
            User user = userService.createUser(username, password, roles);
            if (rootNodeId != null) {
                user.setRootNodeId(rootNodeId);
                userService.saveUser(user);
            }

            return "redirect:/admin/users";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", new User());
            return "admin/user-form";
        }
    }
    
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        userService.getUserById(id).ifPresent(user -> {
            model.addAttribute("user", user);
            model.addAttribute("title", "Modifier l'utilisateur");
        });
        return "admin/user-form";
    }
    
    @PostMapping("/edit/{id}")
    public String updateUser(@PathVariable Long id,
                           @RequestParam String username,
                           @RequestParam(required = false) String password,
                           @RequestParam Set<String> roles,
                           @RequestParam(required = false) Long rootNodeId,
                           Model model) {
        
        try {
            // Récupérer l'utilisateur existant
            User existingUser = userService.getUserById(id)
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            // Mettre à jour les champs
            existingUser.setUsername(username);
            if (password != null && !password.isEmpty()) {
                existingUser.setPassword(password); // Le mot de passe sera encodé dans le service
            }

            // Mettre à jour le rootNodeId si fourni
            if (rootNodeId != null) {
                existingUser.setRootNodeId(rootNodeId);
            }

            // Convertir les noms de rôles en objets Role - mais on ne fait pas cela directement ici
            // Car c'est géré par UserService qui sait comment traiter les roles
            existingUser.setRoles(roles.stream().map(Role::new).collect(Collectors.toSet()));
            
            userService.saveUser(existingUser);
            return "redirect:/admin/users";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", new User());
            return "admin/user-form";
        }
    }
    
    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }

    // Ajout de la méthode pour réinitialiser le mot de passe
    @PostMapping("/reset-password/{id}")
    public String resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return "redirect:/admin/users";
    }
}
